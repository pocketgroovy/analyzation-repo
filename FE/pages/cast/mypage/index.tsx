import { GetServerSideProps, NextPage } from 'next'

import React, { useEffect, useState } from 'react'
import { useRouter } from 'next/router'
import modelResourceApi from '../../../services/modelResource'
import myPageApi from '../../../services/mypageResource'
import style from '~/cast/mypage/mypage.module.css'
import castTopApi from '../../../services/cast-top'
import CastLayout from '../../../components/layouts/cast-layout/cast-layout'
import nl2br from 'react-nl2br'
import Link from 'next/link';
import { openNewTab, whichGenreName } from 'utils/myPage'
import { formatCurrency, changeUrlImageToIcon } from '../../../utils/formats'
import { formatAuthToken, formatDate } from '../../../utils/formats'
import BankRegisterModal from '~/cast-top/popup/bank-register/bank-register'
import castInvoiceResourceApi from 'services/castInvoiceResource'


const MyPage: NextPage = ({ data, dataCountAdmin, auth, xsrfToken, sessionToken, }: any) => {
	const router = useRouter()

	const [show, setShow] = useState(false)
	const [showTopBtn, setShowTopBtn] = useState(false)
	const [contentType, setContentType] = useState<number>()
	const [productionIconUrl, setProductionIconUrl] = useState<string>()
	const mypageStogare = `MyPageJob`;
	const isMoreSideBar = data?.self?.agencyCode !== 'GHHm'


	const changePage = (url: string) => {
		router.push(url)
	}

	const openNoticeDetailModalTh = (id: string) => {
		router.push(`/cast/notice/${id}`)
	}

	const hasMarriage = (boolean: boolean) => {
		if (boolean) {
			return "既婚"
		} else {
			return "未婚"
		}
	}

	const booleanToString = (productionAffiliation: boolean) => {
		if (productionAffiliation) {
			return "あり";
		} else {
			return "なし";
		}
	}

	const productionCheck = (isProductionAffiliation: boolean) => {
		if (isProductionAffiliation) {
			if (data?.modelOne?.productionName) {
				return data?.modelOne?.productionName;
			} else {
				return "---";
			}
		} else {
			return "なし";
		}
	}

	const todoLink = (todo: any) => {
		if (todo?.todoType === 2) {
			const job = {
				jobToken: todo?.jobToken,
				jobName: todo?.jobName,
				jobId: todo?.jobId,
				jobDetailUrl: todo?.url
			};
			localStorage.setItem(mypageStogare, JSON.stringify(job))
			setTimeout(() => changePage('/cast/report/'), 1000)
		} else {
			changePage(todo?.url)
		}
	}

	useEffect(() => {
		const fetchData = async () => {
			try {
				const config = {
					Cookie: formatAuthToken(sessionToken, xsrfToken),
					'X-Xsrf-Token': xsrfToken,
				}

				const bankAccountInfoData = await castInvoiceResourceApi.getBankAccount(config)
				const castInfoData = await castInvoiceResourceApi.getCastInfo(config)

				const isNotInEnterprise = !castInfoData?.inProduction
				const notBankRegistered = !bankAccountInfoData?.accountNumber
				const notRegisteredAccountNameType = !bankAccountInfoData?.accountNameType
				const notRegisteredBusinessCode = !bankAccountInfoData?.businessCode
  				const notRegisteredBankCode = !bankAccountInfoData?.bankCode
  				const notRegisteredBranchCode = !bankAccountInfoData?.branchCode
  				const notRegisteredAccountType = !bankAccountInfoData?.accountType
  				const notRegisteredAccountHolderNameKana = !bankAccountInfoData?.accountHolderNameKana
  				const notRegisteredAccountHolderName = !bankAccountInfoData?.accountHolderName

				const needToRegisterAgain = !bankAccountInfoData?.bankCode && !bankAccountInfoData?.branchCode // for old bank-registed cast

				const status = isNotInEnterprise 
								&& (notBankRegistered 
									|| needToRegisterAgain
									|| notRegisteredAccountNameType
									|| notRegisteredBankCode
									|| notRegisteredBranchCode
									|| notRegisteredAccountType
									|| notRegisteredAccountHolderNameKana
									|| notRegisteredAccountHolderName
									|| !notRegisteredAccountNameType && bankAccountInfoData?.accountNameType === 'LEGAL' && notRegisteredBusinessCode
									)
				setShow(status)

			} catch (error) {
				console.error('Error fetching data:', error)
				setShow(false)
			}
		}

		fetchData()
	}, [])

	useEffect(() => {
		setContentType(1)
		async () => {
			let productionIconRes = await castTopApi?.getProductionIcon()
			if (productionIconRes?.data) {
				setProductionIconUrl(
					`/uploaded/castlist/${productionIconRes?.data?.tagCastListId}/${productionIconRes?.data?.castGenreImage}`
				)
			} else {
				setProductionIconUrl('/images/enterprise/prod-noimage.png')
			}
		}
	}, [])

	useEffect(() => {
		if (!data) {
			router.push('/cast/login-form')
		}
	}, [router])

	useEffect(() => {
		window.addEventListener('scroll', () => {
			if (window.scrollY > 200) {
				setShowTopBtn(true);
			} else {
				setShowTopBtn(false);
			}
		});
	}, []);

	if (!data) {
		return null
	}

	return (
		<>
			<CastLayout
				isTopReduce={isMoreSideBar}
				isDisplayPaymentRecord={dataCountAdmin?.result}
				title="CLOUDCASTING"
				auth={data.auth}
				displayFooter={false}
			>
				<a onClick={() => { window.scrollTo({ top: 0, left: 0, behavior: 'smooth' }); }}
					className={[style['mypage-gototop'], style.pc, !showTopBtn ? style['mypage-gototop--hidden'] : ''].join(' ')}>
				</a>
				<div className={style['area-all']} style={{ fontSize: '14px ' }}>
					<div className={style['area-pc']}>
						<div className={style['mypage-container']}>
							<div className={style['mypage-container__inner']}>
								<div className={style['mypage-main']}>
									{!data?.hasBankAccount && !auth?.agencyCode ? <div className={style['mypage-main-red']}>
										<div className={style['mypage-main-red__left']}>
											<p className={style['mypage-main-red__title']}>振込先（支払先）口座のご登録はお済みですか？</p>
											<p className={style['mypage-main-red__text']}>振込先が未定です。口座情報をご登録ください。</p>
										</div>
										<div className={style['mypage-orangebtn']}>
											<button onClick={() => changePage('/cast/bank-invoice')} className={style['btn-icon']}>振込口座設定</button>
										</div>
									</div> : null}
									<ul className={style['mypage-main-tab']} >
										<li className={[style['mypage-main-tab__list'], style['mypage-main-tab__list--todo'], contentType == 1 ? style['current'] : null].join(' ')}>
											<button onClick={() => setContentType(1)}>ToDo</button>
										</li>
										<li className={[style['mypage-main-tab__list'], style['mypage-main-tab__list--news'], contentType == 2 ? style['current'] : null].join(' ')}>
											<button onClick={() => setContentType(2)}>お知らせ</button>
										</li>
									</ul>
									{contentType == 1 ? <div className={style['mypage-main-todo']}>
										<ul className={style['mypage-main-todo__list-beginner']}>
											{data?.todos?.map((todo: any, index: number) =>
												<li key={index} className={style['mypage-main-todo__list-beginner__item']}>
													<button onClick={() => todoLink(todo)}>
														<div className={style['mypage-main-todo__list-beginner__item__img']}>
															<img src={todo.imagePath} alt="" />
														</div>
														<div className={style['mypage-main-todo__list-beginner__item__list-right']}>
															<p className={style['mypage-main-todo__list-beginner__item__title']}>
																{todo.title}</p>
															<p className={style['mypage-main-todo__list-beginner__item__content']}>
																{todo.detail}</p>
														</div>
													</button>
												</li>
											)
											}
										</ul>
										<div className={style['mypage-main-todo__btn']}>
											<button onClick={() => changePage('/cast/todo')}>ToDo一覧を見る</button>
										</div>
									</div> : null}
									{contentType == 2 ? <div className={style['mypage-main-news']}>
										<ul className={style['mypage-main-news__list']}>
											{data?.notices?.content.map((notice: any, index: number) =>
												<li key={index} className={style['mypage-main-news__list__item']}>
													<button onClick={() => openNoticeDetailModalTh(notice.id)}>
														<div className={style['mypage-main-news__list__item__img']}>
														</div>
														<div className={style['mypage-main-news__list__item__list-right']}>
															<p className={style['mypage-main-news__list__item__date']}>
																{formatDate(notice?.startDisplayDatetime, 'YYYY.M.D')}</p>
															<p className={style['mypage-main-news__list__item__content']}>
																{notice.title}</p>
														</div>
													</button>
												</li>)}
										</ul>
										<div className={style['mypage-main-news__btn']}>
											<button onClick={() => changePage('/cast/notice')}>お知らせ一覧を見る</button>
										</div>
									</div> : null}

									<ul className={[style['mypage-main-banner'], style['pc']].join(' ')}>
										<li className={style['mypage-main-banner__list']}>
											<button onClick={() => changePage('/cast/setting')}>
												<img src="/images/model/bnr-setting.png" srcSet="/images/model/bnr-setting.png 1x,/images/model/bnr-setting@2x.png 2x" width="248" height="140" alt="各種設定" />
											</button>
										</li>

										<li className={style['mypage-main-banner__list']}>
											<button onClick={() => changePage('/cast/skilllist')}>
												<img src="/images/model/bnr-skill.png" srcSet="/images/model/bnr-skill.png 1x,/images/model/bnr-skill@2x.png 2x" width="248" height="140" alt="スキルの編集" />
											</button>
										</li>
										<li className={style['mypage-main-banner__list']}>
											<button onClick={() => changePage('/cast/setting/line')}>
												<img src="/images/model/bnr-line.png" srcSet="/images/model/bnr-line.png 1x,/images/model/bnr-line@2x.png 2x" width="248" height="140" alt="LINE通知設定" />
											</button>
										</li>
										<li className={style['mypage-main-banner__list']}>
											<button onClick={() => { openNewTab("https://cast-guide.cloudcasting.jp/") }}>
												<img src="/images/model/bnr-guide.png" srcSet="/images/model/bnr-guide.png 1x,/images/model/bnr-guide@2x.png 2x" width="248" height="140" alt="ご利用ガイド" />
											</button>
										</li>
									</ul>

									<div className={style['mypage-main-picsns']}>
										<div className={[style['cast-sidebar-castindex'], style['sp']].join(' ')}>
											<div className={style['cast-sidebar-castindex__pic']}>
												<div className={[style['cast-sidebar-castindex__thumb'], style['usrimg_c']].join(' ')} style={{ backgroundImage: `url('${auth?.imagePath}')` }}>
												</div>
												{auth?.productionId ? <div className={style['cast-sidebar-castindex__thumb-btn']} style={{
													backgroundImage: `url(${productionIconUrl})`
												}}>
												</div> :
													<div className={style['cast-sidebar-castindex__thumb-btn']}>
													</div>
												}
											</div>



											<div className={style['cast-sidebar-castindex__mydate']}>
												<h3 className={style['cast-sidebar-castindex__name']}>
													{data?.modelOne?.name}</h3>
												<p className={style['cast-sidebar-castindex__code']}>プロフィールコード：{data?.modelOne?.profileCode}</p>
											</div>
										</div>

										<div className={[style['mypage-orangebtn'], style['sp']].join(' ')}>
											<Link href="/cast/mypage/profile" passHref><button className={style['btn-icon']}>プロフィールを見る</button></Link>
										</div>

										<div className={style['mypage-main-picsns__contents']}>
											<p className={style['mypage-main-picsns__contents__text']}>宣材写真</p>
											<div className={style['mypage-main-picsns__contents__center']}>
												<div className={style['mypage-main-picsns__contents__main']}>
													<div className={style['mypage-main-picsns__contents__pic']}
														style={{
															backgroundImage: ` url(${changeUrlImageToIcon(data?.modelOne?.bmsImageHash1)})`
														}}
													>

													</div>


													<div className={style['mypage-main-picsns__contents__pic']} style={{ backgroundImage: `url('${changeUrlImageToIcon(data?.modelOne?.image2)}')` }}>
													</div>
													<div className={style['mypage-main-picsns__contents__pic']} style={{ backgroundImage: `url('${changeUrlImageToIcon(data?.modelOne?.image3)}')` }}>
													</div>
													<div className={style['mypage-main-picsns__contents__pic']} style={{ backgroundImage: `url('${changeUrlImageToIcon(data?.modelOne?.image4)}')` }}>
													</div>

												</div>
												<div className={style['mypage-orangebtn']}>
													<button onClick={() => changePage('/cast/profile/image')} className={style['btn-icon']}>写真の更新</button>
												</div>
											</div>
										</div>

										<div className={style['mypage-main-picsns__contents']}>
											<p className={style['mypage-main-picsns__contents__text']}>SNS</p>
											<div className={style['mypage-main-picsns__contents__center']}>
												<div className={style['mypage-main-picsns__contents__main']}>

													<div className={style['mypage-main-picsns__contents__sns']}>
														{(data?.modelOne?.twitterName == null || data?.modelOne?.twitterName == '') ?
															<div className={style['mypage-main-picsns__contents__sns__twitter']}>なし</div> :
															<div className={[style['mypage-main-picsns__contents__sns__twitter'], style['on']].join(' ')}>
																<span className={style['num']}>
																	<span onClick={() => { openNewTab(`https://twitter.com/${data?.modelOne?.twitterName}`) }}>
																		{data?.modelOne?.twitterFollowerCount == null ? 0 : data?.modelOne?.twitterFollowerCount}</span>
																</span>
															</div>}

														{(data?.modelOne?.instagramAccount == null || data?.modelOne?.instagramAccount == '') ?
															<div className={style['mypage-main-picsns__contents__sns__instagram']}>なし</div> :
															<div className={[style['mypage-main-picsns__contents__sns__instagram'], style['on']].join(' ')}>
																<span className={style['num']}>
																	<span onClick={() => { openNewTab(`https://www.instagram.com/${data?.modelOne?.instagramAccount}`) }}>
																		{data?.modelOne?.instagramFollowerCount == null ? 0 : data?.modelOne?.instagramFollowerCount}</span>
																</span>
															</div>}
													</div>
													<div className={style['mypage-main-picsns__contents__sns']}>
														{data?.modelOne?.sns ?
															<>
																{(data?.modelOne?.sns.youtubeChannelUrl == null || data?.modelOne?.sns.youtubeChannelUrl == '') ?
																	<div className={style['mypage-main-picsns__contents__sns__youtube']}>なし</div> :

																	<div className={[style['mypage-main-picsns__contents__sns__youtube'], style['on']].join(' ')} >
																		<span className={style['num']}>
																			<span onClick={() => { openNewTab(data?.modelOne?.sns.youtubeChannelUrl) }}>
																				{data?.modelOne?.sns.youtubeChannelRegisteredCount == null ? 0 : data?.modelOne?.sns.youtubeChannelRegisteredCount}</span>
																		</span>
																	</div>}

																{(data?.modelOne?.sns.tiktokUserId == null || data?.modelOne?.sns.tiktokUserId == '') ?
																	<div className={style['mypage-main-picsns__contents__sns__tiktok']}>なし</div> :
																	<div className={[style['mypage-main-picsns__contents__sns__tiktok'], style['on']].join(' ')}>
																		<span className={style['num']}>
																			<span onClick={() => { openNewTab(`https://www.tiktok.com/@${data?.modelOne?.sns.tiktokUserId}`) }}>
																				{data?.modelOne?.sns.youtubeChannelRegisteredCount == null ? 0 : data?.modelOne?.sns.youtubeChannelRegisteredCount}</span>
																		</span>
																	</div>}
															</>
															:
															<>
																<div className={style['mypage-main-picsns__contents__sns__youtube']}>なし</div>
																<div className={style['mypage-main-picsns__contents__sns__tiktok']}>なし</div>
															</>

														}


														{data?.modelOne?.blogUrl && data?.modelOne?.blogUrl !== '' ?
															<div className={[style['mypage-main-picsns__contents__sns__blog'], style['on']].join(' ')}>
																<span className={style['num']}>
																	<span onClick={() => { openNewTab(data?.modelOne?.blogUrl) }}>blog</span>
																</span>
															</div>
															:
															<div className={style['mypage-main-picsns__contents__sns__blog']}>なし</div>
														}
													</div>
												</div>
												<div className={style['mypage-orangebtn']}>
													<button onClick={() => changePage('/cast/profile/profile#setting-sns')} className={style['btn-icon']}>SNS更新</button>
												</div>
											</div>
										</div>
									</div>

									<ul className={[style['mypage-main-banner'], style['sp']].join(' ')}>
										<li className={style['mypage-main-banner__list']}>
											<button onClick={() => changePage('/cast/setting')}>
												<img src="/images/model/bnr-setting@2x.png" alt="各種設定" />
											</button>
										</li>
										<li className={style['mypage-main-banner__list']}>
											<button onClick={() => changePage('/cast/skilllist')}>
												<img src="/images/model/bnr-skill@2x.png" alt="スキルの編集" />
											</button>
										</li>
										<li className={style['mypage-main-banner__list']}>
											<button onClick={() => changePage('/cast/setting/line')}>
												<img src="/images/model/bnr-line@2x.png" alt="LINE通知設定" />
											</button>
										</li>
										<li className={style['mypage-main-banner__list']}>
											<a href="https://cast-guide.cloudcasting.jp/" target="_blank" rel="noopener noreferrer">
												<img src="/images/model/bnr-guide@2x.png" alt="ご利用ガイド" />
											</a>
										</li>
									</ul>

									<div className={style['mypage-main-profile']}>
										<p className={style['mypage-main-profile__h']}>プロフィール</p>
										<ul className={style['mypage-main-profile__table']}>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>キャッチコピー</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.catchCopy}</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>プロフィール詳細（略歴）</p>
												<div className={style['mypage-main-profile__td']}>
													{nl2br(data?.modelOne?.myAppeal)}
												</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>あなたが出演する<br className={style['pc']} />【YouTube】動画のURL</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.youtubeUrl && data?.modelOne?.youtubeUrl !== '' ?
														<div className={style['mypage-main-profile__media']}>
															<iframe width="320" height="180" src={`https://www.youtube.com/embed/${data?.youtubeUrl}`} frameBorder={0} allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowFullScreen={true}>
															</iframe>
														</div> : null}
												</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>活動実績</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.experience}</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>出演実績</p>
												<div className={style['mypage-main-profile__td']}>
													{nl2br(data?.modelOne?.performance)}
												</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>職業</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.occupation ? data?.modelOne?.occupation : '---'}</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>身長</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.height ? data?.modelOne?.height : '--- '}cm</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>体重</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.weight ? data?.modelOne?.weight : '--- '}kg</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>スリーサイズ</p>
												<div className={style['mypage-main-profile__td']}>
													<span>B {data?.modelOne?.bust > 0 ? data?.modelOne?.bust : "--- "}cm  </span>
													<span>W {data?.modelOne?.waist > 0 ? data?.modelOne?.waist : "--- "}cm  </span>
													<span>H {data?.modelOne?.hip > 0 ? data?.modelOne?.hip : "--- "}cm</span>
												</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>足のサイズ</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.shoeSize} cm</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>既婚未婚</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.hasMarriage ? hasMarriage(data?.modelOne?.hasMarriage) : '---'}
												</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>子ども</p>
												<div className={style['mypage-main-profile__td']}>
													{data?.modelOne?.hasChild ? booleanToString(data?.modelOne?.hasChild) : '---'}
												</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>プロダクション所属</p>
												<div className={style['mypage-main-profile__td']}>
													{productionCheck(data?.modelOne?.productionAffiliation)}</div>
											</li>
											<li className={style['mypage-main-profile__list']}>
												<p className={style['mypage-main-profile__th']}>プロフィール公開設定</p>
												<div className={style['mypage-main-profile__td']}>{data?.modelOne?.isOpenProfile ? '公開' : '非公開'}</div>
											</li>

										</ul>
										<div className={style['mypage-orangebtn']}>
											<button onClick={() => changePage('/cast/profile/profile')} className={style['btn-icon']}>プロフィール編集</button>
										</div>
									</div>

									<div className={style['mypage-main-skill']} style={{ marginBottom: '1.875rem' }}>
										<p className={style['mypage-main-skill__h']}>スキル</p>
										<ul className={style['mypage-main-skillset']}>
											{data?.skill?.map((item: any, index: number) =>
												<li key={index} className={style['mypage-main-skillset__item']}>
													<div className={style['mypage-main-skillset__label']}>
														<span>
															{whichGenreName(item.skillGenreId, data)}</span>
													</div>
													<p className={style['mypage-main-skillset__title']}>
														{item.title}</p>
													<div className={style['mypage-main-skillset-table']}>
														<div className={style['mypage-main-skillset-table__row']}>
															<p className={style['mypage-main-skillset-table__th']}>参考報酬</p>
															<p className={style['mypage-main-skillset-table__td']}>
																{item.referencePrice > 0 ? formatCurrency(item.referencePrice) + '円〜' : 0}</p>
														</div>
														<div className={style['mypage-main-skillset-table__row']}>
															<p className={style['mypage-main-skillset-table__th']}>内容</p>
															<p className={[style['mypage-main-skillset-table__td'], style['noborder']].join(' ')}>
																{nl2br(item.detail)}
															</p>
														</div>
													</div>
												</li>
											)
											}
										</ul>

										{data?.skill?.length == 0 ?
											<p className={style['mypage-main-skillset__none']}>登録はまだありません</p> : null}
										<div className={style['mypage-orangebtn']}>
											<button onClick={() => changePage('/cast/skilllist/')} className={style['btn-icon']}>スキル設定</button>
										</div>
									</div>
								</div>
							</div >
						</div >
						<div className={style['mypage-footer']}>© BIJIN&Co.</div>
					</div >
				</div >

			</CastLayout>
			<BankRegisterModal onClose={() => setShow(false)} show={show} />
		</>
	)
}

export const getServerSideProps: GetServerSideProps = async (context) => {
	const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
	const sessionToken = context.req.cookies['SESSION'] ?? ''
	const subdomain = context.req.headers['host'] ?? ''


	const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`

	const res = await myPageApi.fetchMyPageData({
		'X-XSRF-TOKEN': xsrfToken,
		Cookie: authCookie,
		host: subdomain,
		'X-HOST': subdomain,
	})


	const dataCountAdmin = await modelResourceApi.fetchCountAdminPaymentRecord({
		'X-XSRF-TOKEN': xsrfToken,
		Cookie: authCookie,
		host: subdomain,
		'X-HOST': subdomain,
	})




	let auth = res?.data?.auth;

	auth = await modelResourceApi.fetchAuth({
		'X-XSRF-TOKEN': xsrfToken,
		Cookie: authCookie,
		host: subdomain,
		'X-HOST': subdomain,
	})

	return {
		props: {
			xsrfToken,
			sessionToken,
			data: typeof res?.data === 'object' ? res?.data : null,
			auth: auth?.data,
			dataCountAdmin: typeof dataCountAdmin?.data === 'object' ? dataCountAdmin?.data : null,
		},
	}
}
export default MyPage
