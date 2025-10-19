import React, { useState } from 'react';

import maincss from './main.module.css';
import "slick-carousel/slick/slick.css";
import "slick-carousel/slick/slick-theme.css";
import { formtSilderImageUrl } from '../../../../utils/formats';
import Image from 'next/image';
import dynamic from 'next/dynamic';

const VoiceSlider = dynamic(()=>import('./slider/voice/index'))
const Case2Slider = dynamic(()=>import('./slider/case2/index'))
const AboutSlider = dynamic(()=>import('./slider/about/index'))
const NewsSlider = dynamic(()=>import('./slider/news/index'))

const numberWithCommas = (text: any) => {
	return text?.toString()?.replace(/\B(?=(\d{3})+(?!\d))/g, ',');
};

const Main = ({ isLogin, allCastCount, castList1, castList2, castList3 }: { isLogin: any; allCastCount: any; castList1: any; castList2: any; castList3: any; }) => {

  const [selectedOption, setSelectedOption] = useState("タレント・芸能人");
  const goToSimulator = () => {
  	window.open('simulator/simulator_1', '_blank');
  }

  return (

    <div>
    <body className={isLogin ? maincss['logouttop-body--login60'] : maincss['logouttop-body--0'] } id='top'>
        <div className={maincss['logouttop-mv']}>
			<div className={maincss['logouttop-mv__inner']}>
				<div className={maincss['logouttop-mv__l']}>
					<p className={maincss['logouttop-mv__sub-text']} style={{ letterSpacing: '3.5px' }}>検索から、発注・契約・支払までワンストップ</p>
					<p className={maincss['logouttop-mv__cc-banner-text-black']}>キャスティングを、<br />圧倒的に、スマートに。</p>
					<p className={maincss['logouttop-mv__cc-banner-text-white']}>クラウドキャスティング</p>
					<p className={maincss['logouttop-mv__l-img']}>
						<Image src="/images/logouttop/ranking_out.svg" alt="年間成立オファー10,000件突破！、登録キャスト38,000人突破！、ご利用事業者18,000社突破！" width="541" height="97"/>
					</p>
				</div>
				<div className={maincss['logouttop-mv__r-img']}>
					<Image src="/images/logouttop/mv-main.png" alt="" width="620" height="400" />
				</div>
			</div>
			<div className={maincss['logouttop-mv__flex']} style={{ marginTop: '40px'}}>
				<p className={maincss['logouttop-mv__btn']}><a href="/client/public/register">新規登録</a></p>
			</div>
			<div className={ `${maincss['logouttop-mv__flex']} ${maincss['pc']}` } style={{ marginTop: '30px' }}>
				<p className={maincss['logouttop-mv__url']}><a href="/about/">クラウドキャスティングとは</a></p>
				<p className={maincss['logouttop-mv__url']}> | </p>
				<p className={maincss['logouttop-mv__url']}><a href="/cast/" target={"_blank"}>キャスト登録はこちら</a></p>
				<p className={maincss['logouttop-mv__url']}> | </p>
				<p className={maincss['logouttop-mv__url']}><a href="/production/">芸能事務所の方はこちら</a></p>
			</div>
			<div className={ `${maincss['logouttop-mv__not-flex']} ${maincss['sp']}` } style={{ marginTop: '30px' }}>
				<p className={maincss['logouttop-mv__url']}><a href="/about/">クラウドキャスティングとは</a></p>
				<p className={maincss['logouttop-mv__url']}><a href="/cast/" target={"_blank"}>キャスト登録はこちら</a></p>
				<p className={maincss['logouttop-mv__url']}><a href="/production/">芸能事務所の方はこちら</a></p>
			</div>
		</div>

		<div className={maincss['logouttop-news']}>
			<div>
				<p className={maincss['logouttop-news__head-text']} style={{ textAlign:'center' }}>NEWS</p>
			</div>
			<div>
				<p className={maincss['logouttop-news__detail-text']} style={{ textAlign:'center' }}>お知らせ</p>
			</div>
			<div className={`${maincss['logouttop-news__content']} ${maincss['pc']}`}>
				<div className={maincss['logouttop-news__content__element']}>
					<div className={maincss['logouttop-news__content__element-head']}>
						<Image src="/images/logouttop/news-offer-report.png" alt="" width="116" height="109" />
					</div>
					<p style={{ fontWeight: 'bold', marginTop: '10px'}}>投稿物をチェックする（SNS投稿の確認）</p>
					<p>ステマ投稿の対策や広告表現の<br/>
						チェックなどにご活用いただけます。<br/>&nbsp;</p>
					<p className={maincss['logouttop-news__content__element-url']} style={{ textAlign: 'right'}}> <a href="https://guide.cloudcasting.jp/howtouse/offer_correspondence/offer_report/" target={'_blank'}>詳しくはこちら</a></p>
				</div>
				<div className={maincss['logouttop-news__content__element']}>
					<div className={maincss['logouttop-news__content__element-head']}>
						<Image src="/images/logouttop/news-stealth-marketing-client.png" alt="" width="135" height="109" />
					</div>
					<p style={{ fontWeight: 'bold', marginTop: '10px'}}>ステルスマーケティング防止の対策について</p>
					<p>令和5年10月1日よりステルスマーケティングは景品表示法違反となりました。</p>
					<p className={maincss['logouttop-news__content__element-url']} style={{ textAlign: 'right'}}> <a href="https://guide.cloudcasting.jp/stealth_marketing_client/" target={'_blank'}>詳しくはこちら</a></p>
				</div>
				<div className={maincss['logouttop-news__content__element']}>
					<div className={maincss['logouttop-news__content__element-head']}>
						<Image src="/images/logouttop/news-cast-profile.webp" alt="" width="109" height="110" />
					</div>
					<p style={{ fontWeight: 'bold', marginTop: '10px'}}>キャストプロフィールリニューアル</p>
					<p>SNSの「平均いいね数」や「平均コメント数」などの数値も確認できるようになりました！<br/>&nbsp;</p>
					<p className={maincss['logouttop-news__content__element-url']} style={{ textAlign: 'right'}}> <a href="https://guide.cloudcasting.jp/howtouse/profile/cast-profile/" target={'_blank'}>詳しくはこちら</a></p>
				</div>
				<div className={maincss['logouttop-news__content__element']}>
					<div className={maincss['logouttop-news__content__element-head']} style={{ marginRight: '0' }}>
						<Image src="/images/logouttop/news-increase-actual-costs.png" alt="" width="131" height="110" />
					</div>
					<p style={{ fontWeight: 'bold', marginTop: '10px'}}>増額支払サービス変更</p>
					<p>交通費・食材代・衣装代・ヘアメイクなど、報酬とは別に「実費増額」が選択できるようになりました！<br/>&nbsp;</p>
					<p className={maincss['logouttop-news__content__element-url']} style={{ textAlign: 'right'}}> <a href="https://guide.cloudcasting.jp/information/increase-actual-costs/" target={'_blank'}>詳しくはこちら</a></p>
				</div>
			</div>
			<div className={maincss['sp']} style={{ marginBottom: '10px' }}>&nbsp;</div>
			<NewsSlider />
			<div className={maincss['sp']} style={{ marginBottom: '20px' }}>&nbsp;</div>
		</div>
		
		<div className={maincss['logouttop-about']}>
			<div className={maincss['logouttop-about__inner']}>
				<p className={maincss['logouttop-about__h']}>ABOUT</p>
				<p className={maincss['logouttop-about__h-bottom']}>クラウドキャスティングが選ばれる理由</p>
				<ul className={[maincss['logouttop-about__contents'], maincss['pc']].join(' ')}>
					<li className={maincss['logouttop-about__box']}>
						<p className={maincss['logouttop-about__num']}>1</p>
						<p className={maincss['logouttop-about__about']}>圧倒的<br />キャスト登録数</p>
						<p className={maincss['logouttop-about__img']}><Image src="/images/logouttop/about-1.svg" alt="" width="182" height="120" /></p>
						<p className={maincss['logouttop-about__text']}>さまざまな才能を持つキャストが30,000名以上登録</p>
					</li>
					<li className={maincss['logouttop-about__box']}>
						<p className={maincss['logouttop-about__num']}>2</p>
						<p className={maincss['logouttop-about__about']}>業界最高水準の<br />コストパフォーマンス</p>
						<p className={maincss['logouttop-about__img']}><Image src="/images/logouttop/about-2.svg" alt="" width="180" height="122" /></p>
						<p className={maincss['logouttop-about__text']}>お仕事依頼（オファー登録）は一切無料<br />起用人数に応じたシンプルな料金設定</p>
					</li>
					<li className={maincss['logouttop-about__box']}>
						<p className={maincss['logouttop-about__num']}>3</p>
						<p className={maincss['logouttop-about__about']}>サイト上で<br />支払・契約を完結</p>
						<p className={maincss['logouttop-about__img']}><Image src="/images/logouttop/about-3.svg" alt="" width="147" height="140" /></p>
						<p className={maincss['logouttop-about__text']}>報酬の支払いは弊社が行いますので、源泉徴収などの面倒な事務処理も一切必要ありません。</p>
					</li>
				</ul>
				<AboutSlider />
			</div>
		</div>

		<div className={maincss['logouttop-registration']}>
			<div className={maincss['logouttop-registration__inner']}>
				<p className={maincss['logouttop-registration__h']}>REGISTRATION</p>
				<p className={maincss['logouttop-registration__h-bottom']}>たった1分！今すぐご登録ください</p>
				<p className={maincss['logouttop-registration__btn']}><a href="/client/public/register">新規登録</a></p>
			</div>
			<p className={maincss['logouttop-registration__link']}><a href="#logouttop-tel">お電話でもご相談いただけます</a></p>
		</div>

		<div className={maincss['logouttop-case']}>
			<div className={maincss['logouttop-case__top']}>
				<p className={maincss['logouttop-case__h']}>CASE</p>				
				{/* <p className={maincss['logouttop-case__h-bottom']}>事例紹介</p> */}
			</div>

			{/* <CaseSlider /> */}

			<div className={maincss['logouttop-case__white']}>
				<p className={[maincss['logouttop-case__h2'], maincss['logouttop-case__h2--black']].join(' ')}>取組事例</p>
				<ul className={[maincss['logouttop-case__contents'], maincss['pc']].join(' ')}>
					<li className={maincss['logouttop-case__contents__list']}>
						<div className={maincss['logouttop-case__contents__pic']}><Image src="/images/logouttop/case-01.jpg" alt="" width="372" height="224" /></div>
						<p className={maincss['logouttop-case__contents__h']}>SNSプロモーション</p>
						<p className={maincss['logouttop-case__contents__text']}>Z世代・学生・新社会人から人気の高い平成フラミンゴさんなどをキャスティング！TikTokでの製品紹介動画を投稿！</p>
					</li>
					<li className={maincss['logouttop-case__contents__list']}>
						<div className={maincss['logouttop-case__contents__pic']}><Image src="/images/logouttop/case-02.jpg" alt="" width="372" height="224" /></div>
						<p className={maincss['logouttop-case__contents__h']}>イメージ契約</p>
						<p className={maincss['logouttop-case__contents__text']}>ふるさと納税・返礼品のイメージキャラクターに井戸田潤さんなど、複数のタレントやインフルエンサーをキャスティング！</p>
					</li>
					<li className={maincss['logouttop-case__contents__list']}>
						<div className={maincss['logouttop-case__contents__pic']}><Image src="/images/logouttop/case-03.jpg" alt="" width="372" height="224" /></div>
						<p className={maincss['logouttop-case__contents__h']}>オウンドメディア</p>
						<p className={maincss['logouttop-case__contents__text']}>プロモーションターゲットに近いタレントやインフルエンサーを多数キャスティング！マガジンコンテンツを制作＆更新！</p>
					</li>
					<li className={maincss['logouttop-case__contents__list']}>
						<div className={maincss['logouttop-case__contents__pic']}><Image src="/images/logouttop/case-04.jpg" alt="" width="372" height="224" /></div>
						<p className={maincss['logouttop-case__contents__h']}>YouTubeタイアップ</p>
						<p className={maincss['logouttop-case__contents__text']}>“バズレシピ”でおなじみの料理研究家リュウジさんをキャスティングし、販売商品を使ったレシピをYouTubeで紹介！</p>
					</li>
					<li className={maincss['logouttop-case__contents__list']}>
						<div className={maincss['logouttop-case__contents__pic']}><Image src="/images/logouttop/case-05.jpg" alt="" width="372" height="224" /></div>
						<p className={maincss['logouttop-case__contents__h']}>イベント出演</p>
						<p className={maincss['logouttop-case__contents__text']}>横浜DeNAベイスターズの試合の始球式に手越祐也さんをキャスティング！WEB企画とPRでメディアにも多数掲載！</p>
					</li>
					<li className={maincss['logouttop-case__contents__list']}>
						<div className={maincss['logouttop-case__contents__pic']}><Image src="/images/logouttop/case-06.jpg" alt="" width="372" height="224" /></div>
						<p className={maincss['logouttop-case__contents__h']}>イベント出演</p>
						<p className={maincss['logouttop-case__contents__text']}>大ブレイク中の人気お笑いコンビ「ミルクボーイ」をキャスティング！施設利用のお客さま限定のイベントを実施！</p>
					</li>
				</ul>
				<Case2Slider />
				<p className={maincss['logouttop-case__btn']}><a href="https://guide.cloudcasting.jp/category/case/" target="_blank" rel="noreferrer">導入事例一覧を見る</a></p>
			</div>
		</div>

		<div className={`${maincss['logouttop-bnr']} ${maincss['pc']}`}>
			<div className={maincss['logouttop-bnr__content']}>
				<Image src="/images/logouttop/img-top-01-copy.png" alt="" width="246" height="160"/>
				<div className={maincss['logouttop-bnr__content-text1']}>
					<p className={maincss['logouttop-bnr__text2']}>あのタレントのオファーはいくらかかるんだろう？</p>
					<p className={maincss['logouttop-bnr__text1']}>キャスティング報酬シミュレーター</p>
				</div>
				<div className={maincss['logouttop-bnr__content-text2']}>
					<p className={maincss['logouttop-bnr__text3']} style={{marginBottom: '12px' }}>オファー時の金額目安を<br/>カンタンシミュレーション</p>
					<div className={maincss['logouttop-bnr__div']} onClick={goToSimulator}><p className={maincss['logouttop-bnr__text4']}>詳しくはこちら</p></div>
				</div>
			</div>
		</div>

		<div className={`${maincss['logouttop-bnr']} ${maincss['sp']}`}>
			<p className={maincss['logouttop-bnr__text1']}>あのタレントのオファーはいくらかかるんだろう？</p>
			<p className={maincss['logouttop-bnr__text2']} style={{ marginBottom: '11px' }}>キャスティング報酬シミュレーター</p>
			<Image src="/images/logouttop/img-top-01-copy.png" alt="" width="214" height="139" />
			<p className={maincss['logouttop-bnr__text3']} style={{ marginTop: '11px', marginBottom: '22px' }}>オファー時の金額目安をカンタンシミュレーション</p>
			<div className={maincss['logouttop-bnr__div']} onClick={goToSimulator}><p className={maincss['logouttop-bnr__text4']}>詳しくはこちら</p></div>
		</div>

		<div className={maincss['logouttop-cast']}>
			<p className={maincss['logouttop-cast__h']}>CAST</p>
			<p className={maincss['logouttop-cast__h-bottom']}>登録キャスト</p>
			<p className={maincss['logouttop-cast__num']}>現在の登録キャスト数：<span>{numberWithCommas(allCastCount)}</span>人</p>
			<p className={[maincss['logouttop-cast__notes'], maincss['pc']].join(' ')}>※プロフィール公開/非公開の登録者合計</p>
			<p className={[maincss['logouttop-cast__notes'], maincss['sp']].join(' ')}>※プロフィール公開/非公開の登録者合計</p>
			<p className={[maincss['logouttop-cast__caution'], maincss['pc']].join(' ')}>プロダクション所属タレントの起用をお考えの方は<a className={maincss['logouttop-cast__url']} href={'/collaboration/productionform/'}>こちらからお問い合わせ</a>ください</p>
			<p className={[maincss['logouttop-cast__caution'], maincss['sp']].join(' ')}>プロダクション所属タレントの起用をお考えの方は<br/><a className={maincss['logouttop-cast__url']} href={'/collaboration/productionform/'}>こちらからお問い合わせ</a>ください</p>

			<div className={maincss['logouttop-cast__tab']}>
				<div className={maincss['logouttop-cast__tab']}>
				<input
				  id="talent"
				  type="radio"
				  value="タレント・芸能人"
				  checked={selectedOption == "タレント・芸能人"}
				  onChange={(e) => setSelectedOption(e.target.value)}
				/>
				<label className={maincss['logouttop-cast__tab__item']} htmlFor="talent">タレント・芸能人</label>
				<input
				  id="instagramer"
				  type="radio"
				  value="インスタグラマー"
				  checked={selectedOption == "インスタグラマー"}
				  onChange={(e) => setSelectedOption(e.target.value)}
				/>
				<label className={maincss['logouttop-cast__tab__item']} htmlFor="instagramer">インスタグラマー</label>
				<input
				  id="youtuber"
				  type="radio"
				  value="YouTuber"
				  checked={selectedOption == "YouTuber"}
				  onChange={(e) => setSelectedOption(e.target.value)}
				/>
				<label className={maincss['logouttop-cast__tab__item']} htmlFor="youtuber">YouTuber</label>
				{selectedOption == "タレント・芸能人" &&
					<div className={maincss['logouttop-cast__contents']}>
						<ul className={maincss['logouttop-cast__list']}>
						  {castList1?.map((item: any, index: any) => {
								return (
									<li key={index} className={maincss['logouttop-cast__cast-info']} >
									  	<div className={maincss['logouttop-cast__cast-info__img']}><div className={maincss['logouttop-cast__cast-info__img-bg']} style={{ backgroundImage: item.bmsImageHash1 ? `url('${formtSilderImageUrl(item.bmsImageHash1)}')` : "" }} ><a href={`/profile/${item.profileCode}`}></a></div></div>
									  	<p className={[maincss['logouttop-cast__cast-info__name'], maincss['pc']].join(' ')}>{item.name}</p>
									  	<p className={[maincss['logouttop-cast__cast-info__catch'], maincss['pc']].join(' ')}>{item.catchCopy}</p>
									</li>
								);
							})}
						</ul>
					</div>
				}
				{selectedOption == "インスタグラマー" &&
					<div className={maincss['logouttop-cast__contents']}>
						<ul className={maincss['logouttop-cast__list']}>
							{castList2?.map((item: any, index: any) => {
								return (
									<li key={index} className={maincss['logouttop-cast__cast-info']} >
										<div className={maincss['logouttop-cast__cast-info__img']}><div className={maincss['logouttop-cast__cast-info__img-bg']} style={{ backgroundImage: item.bmsImageHash1 ? `url('${formtSilderImageUrl(item.bmsImageHash1)}')` : "" }} ><a href={`/profile/${item.profileCode}`}></a></div></div>
										<p className={[maincss['logouttop-cast__cast-info__name'], maincss['pc']].join(' ')}>{item.name}</p>
										<p className={[maincss['logouttop-cast__cast-info__catch'], maincss['pc']].join(' ')}>{item.catchCopy}</p>
									</li>
								);
							})}
						</ul>
					</div>
				}
				{selectedOption == "YouTuber" &&
					<div className={maincss['logouttop-cast__contents']}>
						<ul className={maincss['logouttop-cast__list']}>
							{castList3?.map((item: any, index: any) => {
								return (
									<li key={index} className={maincss['logouttop-cast__cast-info']} >
										<div className={maincss['logouttop-cast__cast-info__img']}><div className={maincss['logouttop-cast__cast-info__img-bg']} style={{ backgroundImage: item.bmsImageHash1 ? `url('${formtSilderImageUrl(item.bmsImageHash1)}')` : "" }} ><a href={`/profile/${item.profileCode}`}></a></div></div>
									  <p className={[maincss['logouttop-cast__cast-info__name'], maincss['pc']].join(' ')}>{item.name}</p>
									  <p className={[maincss['logouttop-cast__cast-info__catch'], maincss['pc']].join(' ')}>{item.catchCopy}</p>
									</li>
								);
							})}
						</ul>
					</div>
				}
			  </div>
			</div>

			<p className={maincss['logouttop-cast__text']}>クラウドキャスティングには、さまざまなスキルを持つタレント・キャストが登録しています。</p>
			<p className={maincss['logouttop-cast__btn']}><a href="/client/home/search">キャスト検索</a></p>
		</div>

		<div className={[maincss['logouttop-function'], maincss['w1024']].join(' ')}>
			<p className={maincss['logouttop-function__h']}>FUNCTIONS</p>
			<p className={maincss['logouttop-function__h-bottom']}>機能紹介</p>
			<div className={maincss['logouttop-function__inner']}>
				<div className={maincss['logouttop-function__wrap']}>
					<div className={[maincss['logouttop-function__white'], maincss['logouttop-function__white--1']].join(' ')}>
						<p className={maincss['logouttop-function__title']}>SUPPORT</p>
						<div className={maincss['logouttop-function__contents']}>
							<p className={maincss['logouttop-function__main-text']}>安心サポート</p>
							<p className={maincss['logouttop-function__sub-text']}>お電話やメールフォームからお問い合わせいただくと、専門スタッフが丁寧にスピード対応いたします。<br />ご要望に合わせてご提案することも可能です。まずはお気軽にお問い合わせください。</p>
						</div>
					</div>
					<div className={maincss['logouttop-function__bg']}></div>
				</div>
				<div className={[maincss['logouttop-function__wrap'], maincss['logouttop-function__wrap--r']].join(' ')}>
					<div className={[maincss['logouttop-function__white'], maincss['logouttop-function__white--2']].join(' ')}>
						<p className={[maincss['logouttop-function__title'], maincss['logouttop-function__title--l']].join(' ')}>TEMPLATE</p>
						<div className={[maincss['logouttop-function__contents'], maincss['logouttop-function__contents--l']].join(' ')}>
							<p className={maincss['logouttop-function__main-text']}>テンプレート機能</p>
							<p className={maincss['logouttop-function__sub-text']}>テンプレート機能とは定型の記載内容を文章の雛形としてかんたんにオファーを作成できる機能です。<br />用途に合わせて「SNSでのPR」や「撮影のご依頼」など多数のテンプレートをご用意しております。<br />テンプレート機能をぜひご利用ください。</p>
						</div>
					</div>
					<div className={[maincss['logouttop-function__bg'], maincss['logouttop-function__bg--r']].join(' ')}></div>
				</div>
				<div className={maincss['logouttop-function__wrap']}>
					<div className={[maincss['logouttop-function__white'], maincss['logouttop-function__white--3']].join(' ')}>
						<p className={maincss['logouttop-function__title']}>SEARCH</p>
						<div className={maincss['logouttop-function__contents']}>
							<p className={maincss['logouttop-function__main-text']}>充実の検索機能</p>
							<p className={maincss['logouttop-function__sub-text']}>登録されてる多数のキャストの中から条件に合うキャストを探すことができます。性別に年齢・身長・出身地などのパーソナルな情報から<br />InstagramやYouTbeのフォロワー数などのSNS情報、<br />さらに、年間10,000件以上のオファー実積からオススメのキャストをお選びいただくことも可能です。</p>
						</div>
					</div>
					<div className={maincss['logouttop-function__bg']}></div>
				</div>
				<div className={[maincss['logouttop-function__wrap'], maincss['logouttop-function__wrap--r']].join(' ')}>
					<div className={[maincss['logouttop-function__white'], maincss['logouttop-function__white--4']].join(' ')}>
						<p className={[maincss['logouttop-function__title'], maincss['logouttop-function__title--l']].join(' ')}>FAVORITES</p>
						<div className={[maincss['logouttop-function__contents'], maincss['logouttop-function__contents--l']].join(' ')}>
							<p className={maincss['logouttop-function__main-text']}>お気に入りリスト</p>
							<p className={maincss['logouttop-function__sub-text']}>クラウドキャスティングに登録されている気になるキャストは「お気に入りリスト」に追加（登録）することで、後からプロフィールの確認や、オファーをまとめて依頼する事もできます。<br />なお、お気に入りリストは他の人には公開されません。 <br /><span>※一括オファーは最大10名まで</span></p>
						</div>
					</div>
					<div className={[maincss['logouttop-function__bg'], maincss['logouttop-function__bg--r']].join(' ')}></div>
				</div>
			</div>
		</div>

		<div className={[maincss['logouttop-function'], maincss['w1025']].join(' ')}>
			<p className={maincss['logouttop-function__h']}>FUNCTIONS</p>
			<p className={maincss['logouttop-function__h-bottom']}>機能紹介</p>
			<div className={maincss['logouttop-function__inner']}>
				<div className={maincss['logouttop-function__img']}><Image src="/images/logouttop/sp-support.svg" width="500" height="179" alt='' /></div>
				<div className={maincss['logouttop-function__contents']}>
					<p className={maincss['logouttop-function__main-text']}>安心サポート</p>
					<p className={maincss['logouttop-function__sub-text']}>お電話やメールフォームからお問い合わせいただくと、専門スタッフが丁寧にスピード対応いたします。<br />ご要望に合わせてご提案することも可能です。まずはお気軽にお問い合わせください。</p>
				</div>
				<div className={maincss['logouttop-function__img']}><Image src="/images/logouttop/sp-template.svg" width="500" height="179" alt='' /></div>
				<div className={[maincss['logouttop-function__contents'], maincss['logouttop-function__contents--l']].join(' ')}>
					<p className={maincss['logouttop-function__main-text']}>テンプレート機能</p>
					<p className={maincss['logouttop-function__sub-text']}>テンプレート機能とは定型の記載内容を文章の雛形としてかんたんにオファーを作成できる機能です。<br />用途に合わせて「SNSでのPR」や「撮影のご依頼」など多数のテンプレートをご用意しております。<br />テンプレート機能をぜひご利用ください。</p>
				</div>
				<div className={maincss['logouttop-function__img']}><Image src="/images/logouttop/sp-search.svg" width="500" height="179" alt='' /></div>
				<div className={maincss['logouttop-function__contents']}>
					<p className={maincss['logouttop-function__main-text']}>充実の検索機能</p>
					<p className={maincss['logouttop-function__sub-text']}>登録されてる多数のキャストの中から条件に合うキャストを探すことができます。性別に年齢・身長・出身地などのパーソナルな情報から<br />InstagramやYouTbeのフォロワー数などのSNS情報、<br />さらに、年間10,000件以上のオファー実積からオススメのキャストをお選びいただくことも可能です。</p>
				</div>
				<div className={maincss['logouttop-function__img']}><Image src="/images/logouttop/sp-favorites.svg" width="500" height="179" alt='' /></div>
				<div className={[maincss['logouttop-function__contents'], maincss['logouttop-function__contents--l']].join(' ')}>
					<p className={maincss['logouttop-function__main-text']}>お気に入りリスト</p>
					<p className={maincss['logouttop-function__sub-text']}>クラウドキャスティングに登録されている気になるキャストは「お気に入りリスト」に追加（登録）することで、後からプロフィールの確認や、オファーをまとめて依頼する事もできます。<br />なお、お気に入りリストは他の人には公開されません。 <br /><span>※一括オファーは最大10名まで</span></p>
				</div>
			</div>
		</div>

		<div className={maincss['logouttop-voice']}>
			<div className={maincss['logouttop-voice__inner']}>
				<p className={maincss['logouttop-voice__h']}>VOICE</p>
				<p className={maincss['logouttop-voice__h-bottom']}>ご利用者の声</p>
				<div className={[maincss['logouttop-voice__flex'], maincss['pc']].join(' ')}>
					<div className={maincss['logouttop-voice__box']}>
						<p className={maincss['logouttop-voice__text']}>Instagram PR投稿</p>
						<p className={maincss['logouttop-voice__img']}><Image src="/images/logouttop/voice-1.svg" width="115" height="115" alt="" /></p>
						<p className={maincss['logouttop-voice__comment']}>商品についての説明を明確に記載いただいたり、イメージにあった可愛い写真を投稿いただけて満足です。</p>
						<p className={maincss['logouttop-voice__detail']}>赤ちゃん向けの商品を紹介してくれるママインスタグラマーを募集。3日間で数十名の応募があり、4名のインスタグラマーを起用して商品をPRいただきました。</p>
					</div>
					<div className={maincss['logouttop-voice__box']}>
						<p className={maincss['logouttop-voice__text']}>イメージ撮影/男女モデル募集</p>
						<p className={maincss['logouttop-voice__img']}><Image src="/images/logouttop/voice-2.svg" width="115" height="115" alt="" /></p>
						<p className={maincss['logouttop-voice__comment']}>最高の笑顔と姿勢でとても素敵な写真を撮ることができました！ありがとうございました。</p>
						<p className={maincss['logouttop-voice__detail']}>地方撮影のモデルを募集。交通費負担や近隣県からの応募を募るなどの工夫で数十名の応募を獲得。メッセージを使った細やかなやり取りでスムーズに撮影が完了しました。</p>
					</div>
					<div className={maincss['logouttop-voice__box']}>
						<p className={maincss['logouttop-voice__text']}>コンテンツ作成</p>
						<p className={maincss['logouttop-voice__img']}><Image src="/images/logouttop/voice-3.svg" width="115" height="115" alt="" /></p>
						<p className={maincss['logouttop-voice__comment']}>作成いただいたコンテンツはYouTubeの内容もきちんと作りこみがされており、見た職員から好評でした。</p>
						<p className={maincss['logouttop-voice__detail']}>特定の職業従事者など、ニッチなターゲット層に商品をPRしてくれるYouTuberへ指名オファー。チャンネルでの紹介はもちろん、サイトコンテンツとしても紹介させていただきました。</p>
					</div>
				</div>
				<VoiceSlider />
			</div>
		</div>

		<div className={maincss['logouttop-achievement']}>
			<div className={maincss['logouttop-achievement__inner']}>
				<p className={maincss['logouttop-achievement__h']}>CUSTOMERS</p>
				<p className={maincss['logouttop-achievement__h-bottom']} style={{ marginBottom: '10px' }}>導入企業例</p>
				<p className={maincss['logouttop-achievement__h-bottom-caution']}>※一部抜粋</p>
				<p className={maincss['logouttop-achievement__title']}><span>CLIENT</span></p>
				<p className={[maincss['logouttop-achievement__img'], maincss['pc']].join(' ')}><Image alt="" src="/images/logouttop/logo_client_group.png" width="1046" height="126" /></p>
				<p className={[maincss['logouttop-achievement__img'], maincss['sp']].join(' ')}><Image alt="" src="/images/logouttop/logo_client_group_SP.png" width="412" height="182" /></p>
				<p className={maincss['logouttop-achievement__title']}><span>PRODUCTION</span></p>
				<p className={[maincss['logouttop-achievement__img'], maincss['pc']].join(' ')} style={{ marginBottom: '40px' }}><Image alt="" src="/images/logouttop/logo_production_group.png" width="1090" height="480" /></p>
				<p className={[maincss['logouttop-achievement__img'], maincss['sp']].join(' ')}><Image alt="" src="/images/logouttop/logo_production_group_sp.png" width="430" height="270" /></p>
				<p className={maincss['logouttop-achievement__link']} style={{ textAlign: 'right' }}><a href="/collaboration/productionform/productionlist">提携プロダクション一覧</a></p>
				<p className={maincss['logouttop-achievement__guide']}>プロダクション所属タレントを起用したい方はこちら</p>
				<p className={maincss['logouttop-achievement__btn']}><a href="/collaboration/productionform/">提携プロダクションに関してのお問い合わせ</a></p>
			</div>          
		</div>

		<div className={maincss['logouttop-flow']}>
			<p className={maincss['logouttop-flow__h']}>FLOW</p>
			<p className={maincss['logouttop-flow__h-bottom']}>お仕事依頼の流れ</p>
			<div className={maincss['logouttop-flow__inner']}>
				<ul className={maincss['logouttop-flow__flow']}>
					<li className={maincss['logouttop-flow__list']}>
						<p className={maincss['logouttop-flow__num']}><span>01</span></p>
						<div className={maincss['logouttop-flow__r']}>
							<p className={maincss['logouttop-flow__title']}>新規登録・ログイン</p>
							<p className={maincss['logouttop-flow__text']}>まずはクラウドキャスティングのアカウント登録、ログインをお願いします。<br />オファー登録までは一切無料、起用人数に応じたシンプルな料金設定です。</p>
						</div>
					</li>
					<li className={maincss['logouttop-flow__list']}>
						<p className={[maincss['logouttop-flow__num'], maincss['logouttop-flow__num--02']].join(' ')}><span>02</span></p>
						<div className={maincss['logouttop-flow__r']}>
							<p className={maincss['logouttop-flow__title']}>お仕事依頼（オファー作成）</p>
							<p className={maincss['logouttop-flow__text']}>登録するさまざまなキャストに簡単にオファーを送ることができます。<br />多数の応募者から選考する募集オファー、または条件に合うキャストに直接依頼する指名オファーの形式で登録し、<br />申請します。</p>
						</div>
					</li>
					<li className={maincss['logouttop-flow__list']}>
						<p className={[maincss['logouttop-flow__num'], maincss['logouttop-flow__num--03']].join(' ')}><span>03</span></p>
						<div className={maincss['logouttop-flow__r']}>
							<p className={maincss['logouttop-flow__title']}>事務局審査</p>
							<p className={maincss['logouttop-flow__text']}>オファーはクラウドキャスティング利用規約の審査基準に照らし、審査・承認されたもののみが公開されます。<br />オファー作成から運用まで事務局に全てご依頼いただくことも可能です。</p>
						</div>
					</li>
					<li className={maincss['logouttop-flow__list']}>
						<p className={[maincss['logouttop-flow__num'], maincss['logouttop-flow__num--04']].join(' ')}><span>04</span></p>
						<div className={maincss['logouttop-flow__r']}>
							<p className={maincss['logouttop-flow__title']}>キャストの選考</p>
							<p className={maincss['logouttop-flow__text']}>オファーへの参加を希望するキャストの中から起用者を選定してください。<br />すべての支払はクラウドキャスティングにて一元管理、オファー内で契約を成立・更新することができます。</p>
						</div>
					</li>
					<li className={maincss['logouttop-flow__list']}>
						<p className={[maincss['logouttop-flow__num'], maincss['logouttop-flow__num--05']].join(' ')}><span>05</span></p>
						<div className={maincss['logouttop-flow__r']}>
							<p className={maincss['logouttop-flow__title']}>キャスティング成立</p>
							<p className={maincss['logouttop-flow__text']}>決済後に、合格者にコンタクトを取ることが事ができます。細かな打ち合わせなどをメッセージで伝えましょう。</p>
						</div>
					</li>
				</ul>
				<p className={[maincss['logouttop-flow__link'], maincss['pc']].join(' ')}><a href="https://guide.cloudcasting.jp/howtouse/" target="_blank" rel="noreferrer">詳しい「ご利用の流れ」について</a></p>
				<p className={[maincss['logouttop-flow__link'], maincss['pc']].join(' ')}><a href="https://guide.cloudcasting.jp/charge/" target="_blank" rel="noreferrer">詳しい「ご利用料金」について</a></p>
			</div>          
			<p className={[maincss['logouttop-flow__link'], maincss['sp']].join(' ')}><a href="https://guide.cloudcasting.jp/howtouse/" target="_blank" rel="noreferrer">詳しい「ご利用の流れ」について</a></p>
			<p className={[maincss['logouttop-flow__link'], maincss['sp']].join(' ')}><a href="https://guide.cloudcasting.jp/charge/" target="_blank" rel="noreferrer">詳しい「ご利用料金」について</a></p>
		</div>

		<div className={maincss['logouttop-faq']}>
			<p className={maincss['logouttop-faq__h']}>FAQ</p>
			<p className={maincss['logouttop-faq__h-bottom']}>よくお寄せいただくご質問と<br className={maincss['sp']} />回答をご紹介します。</p>
			<div className={maincss['logouttop-faq__inner']}>
				<div className={maincss['logouttop-faq__green']}>
					<input id="faq-check1" className={maincss['logouttop-faq__check']} type="checkbox" />
					<label className={maincss['logouttop-faq__label']} htmlFor="faq-check1">使用できないメールアドレスはありますか？</label>
					<div className={maincss['logouttop-faq__content']}>
					  <p className={maincss['logouttop-faq__content-text']}>法人の事業者さまはフリーメールはご利用いただけません。法人アドレスでのご登録が必要です。ご注意ください。</p>
					</div>
				</div>
				<div className={maincss['logouttop-faq__green']}>
					<input id="faq-check2" className={maincss['logouttop-faq__check']} type="checkbox" />
					<label className={maincss['logouttop-faq__label']} htmlFor="faq-check2">支払い方法は何がありますか？</label>
					<div className={maincss['logouttop-faq__content']}>
					  <p className={maincss['logouttop-faq__content-text']}>クレジットカード決済、請求書払い（マネーフォワード）からご利用いただけます。<br />請求書払いのご利用には、所定の審査が必要となります。</p>
					  <p className={maincss['logouttop-faq__content-link']}><a href="https://guide.cloudcasting.jp/howtouse/settlement/" target="_blank" rel="noreferrer">詳しい「お支払い方法」について</a></p>
					</div>
				</div>
				<div className={maincss['logouttop-faq__green']}>
					<input id="faq-check3" className={maincss['logouttop-faq__check']} type="checkbox" />
					<label className={maincss['logouttop-faq__label']} htmlFor="faq-check3">あまり詳しいことがわからないのですが大丈夫でしょうか？</label>
					<div className={maincss['logouttop-faq__content']}>
					  <p className={maincss['logouttop-faq__content-text']}>問題ございません。お問い合わせいただければ事務局が1からサポートいたします。<br />またインフルエンサーマーケティングにもご活用いただけるお得なパッケージプランなど、オファー作成から運用まで事務局に全てご依頼いただくことも可能です。ぜひご活用ください。</p>
					  <p className={maincss['logouttop-faq__content-link']}><a href="https://guide.cloudcasting.jp/document/" target="_blank" rel="noreferrer">おすすめパッケージプラン</a></p>
					</div>
				</div>
				<div className={maincss['logouttop-faq__green']}>
					<input id="faq-check4" className={maincss['logouttop-faq__check']} type="checkbox" />
					<label className={maincss['logouttop-faq__label']} htmlFor="faq-check4">インフルエンサーとして登録したいです</label>
					<div className={maincss['logouttop-faq__content']}>
					  <p className={maincss['logouttop-faq__content-text']}>キャストとして仕事を受けたい方はこちらからご登録ください。</p>
					  <p className={maincss['logouttop-faq__content-link']}><a href="https://cloudcasting.jp/cast/" target="_blank" rel="noreferrer">キャスト登録</a></p>
					</div>
				</div>
				<p className={maincss['logouttop-faq__link']}><a href="https://guide.cloudcasting.jp/faq/" target="_blank" rel="noreferrer">よくある質問をもっと見る</a></p>
			</div>
			<div id="logouttop-tel" className={maincss['logouttop-faq__inner-02']}>
				<p className={maincss['logouttop-faq__tel-h']}>＼お電話でもご相談いただけます／</p>
				<div className={maincss['logouttop-faq__tel-flex']}>
					<p className={maincss['logouttop-faq__tel-text']}>こちらに記載のない内容についてもお気軽にお問い合わせください。<br />ご登録を本格的にご検討の方から、情報収集段階の方まで、幅広くお問い合わせいただいております。<br />専門のスタッフが丁寧にスピード対応いたします。お客さまの要望に合わせてご提案することも可能です。<br />まずはお気軽にお問い合わせください。</p>
					<div className={maincss['logouttop-faq__tel-r']}>
						<p className={maincss['logouttop-faq__tel-num']}><a href="tel:05038164240">050-3816-4240</a></p>
						<p className={maincss['logouttop-faq__tel-bottom']}>受付時間：10:00-18:00（土日祝休み）</p>
					</div>
				</div>
			</div>
		</div>

		<div className={maincss['logouttop-registration']}>
			<div className={maincss['logouttop-registration__inner']}>
				<p className={maincss['logouttop-registration__h']}>REGISTRATION</p>
				<p className={maincss['logouttop-registration__h-bottom']}>たった1分！今すぐご登録ください</p>
				<p className={maincss['logouttop-registration__btn']}><a href="/client/public/register">新規登録</a></p>
			</div>
		</div>
		</body>

  </div>
  );
};

export default Main;
