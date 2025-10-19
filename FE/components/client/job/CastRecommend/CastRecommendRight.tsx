import moment from 'moment'
import Link from 'next/link'
import { useEffect, useRef, useState } from 'react'
import clientResource from 'services/clientResource'
import { CastRecommendDetail } from 'types/CastRecommend'
import { changeUrlImageToIcon, formatCurrency } from 'utils/formats'
import { profile, getProposalReason } from 'utils/jobConstant'
import style from '../CastManager/styleCastManager.module.css'
import RecommendModal from './RecommendModal'

export type proposalType = {
  reasonSendingProposal: any
  detailedReason: any
}

const CastRecommendRight = ({ castId, jobId }: any) => {
  const [detail, setDetail] = useState<CastRecommendDetail>({ cast: {}, logo: {}, client: {}, recommend: {}, job: {} })
  const [currentTime, setCurrentTime] = useState(0)
  const videoRef = useRef<HTMLVideoElement>(null)
  const [showModal, setShowModal] = useState(false)
  const [proposal, setProposal] = useState<proposalType>({ reasonSendingProposal: null, detailedReason: null })
  const closeRecommendModal = () => {
    setShowModal(false)
  }

  const fetchDetail = async () => {
    const result = await clientResource.getCastRecommendDetail(castId, jobId)
    console.log('detail = ', result?.data)
    setDetail(result?.data || {})
  }

  const getProposal = async () => {
    const result = await clientResource.getProposal(jobId, castId)
    if (result?.data) {
      setProposal(result.data)
    }
  }

  useEffect(() => {
    getProposal()
    fetchDetail()
  }, [castId])

  useEffect(() => {
    if (detail.recommend?.video && videoRef?.current) {
      videoRef.current.load()
    }
  }, [detail.recommend?.video, videoRef])

  const createOfferForCastRecommend = async (jobId: any, modelId: any) => {
    const result = await clientResource.createRecommendOffer(jobId, modelId)
    if (result?.data?.jobToken != null) {
      window.location.href = `/client/cast-offer/1/${result.data.jobToken}`
    }
  }

  const changeURLFile = (urlFile: any) => {
    if (urlFile) {
      var fileSplitArr = urlFile.split('/')
      return fileSplitArr[0] + '/' + detail.job.obfuscatedJobId + '/' + fileSplitArr[2] + '/' + fileSplitArr[3]
    }
    return null
  }

  const image1Recommend = '/uploaded/' + changeURLFile(detail.recommend?.image1)
  const image2Recommend = '/uploaded/' + changeURLFile(detail.recommend?.image2)

  return (
    <>
      {showModal && (
        <div className={style['recommend-modal']}>
          <RecommendModal onClose={closeRecommendModal} jobId={jobId} modelId={castId} />
        </div>
      )}
      <div className={style['offerCast-right']}>
        <div>
          <p className={style['production-red']}>
            プロダクションから提案が届いています。
            <br />
            提案条件を了承し起用する場合は、「提案条件からオファーする」のボタンから指名オファーを作成していただけます。
          </p>
          <div className={style['production-box']}>
            <div className={style['production-profile']}>
              <div className={style['production-profile__l']}>
                <p
                  className={style['production-profile__pic']}
                  style={{ backgroundImage: `url(${changeUrlImageToIcon(detail?.cast?.bmsImageHash1 || '')})` }}
                ></p>
                <p className={style['production-profile__link']}>
                  <Link href={`/profile/${detail.cast?.profileCode}`}>
                    <a>プロフィールを見る</a>
                  </Link>
                </p>
              </div>
              <div className={style['production-profile__r']}>
                <p className={style['production-profile__name']}>{detail.cast?.name}</p>
                <p className={style['production-profile__text']}>{detail.cast?.catchCopy}</p>
                <div className={style['production-profile__prod']}>
                  {detail.logo?.castGenreImage !== null && (
                    <div>
                      <p className={style['production-profile__prod-img']} style={{ backgroundImage: 'none' }}>
                        <img
                          src={`/uploaded/castlist/${detail.logo?.tagCastListId}/${detail.logo?.castGenreImage}`}
                          alt=""
                        />
                      </p>
                    </div>
                  )}
                  {detail.logo?.castGenreImage == null && (
                    <div>
                      <p className={style['production-profile__prod-img']}>
                        <img src="/images/enterprise/prod-noimage.png" alt="" />
                      </p>
                    </div>
                  )}
                  <p className={style['production-profile__prod-text']}>
                    {detail.logo?.urlCode ? (
                      <a onClick={() => profile(detail.logo?.urlCode)}>{detail.cast?.productionName}</a>
                    ) : (
                      <span style={{ fontSize: '14px' }}>{detail.cast?.productionName}</span>
                    )}
                  </p>
                </div>
              </div>
            </div>
            <div className={style['production-proposal']}>
              <div className={style['production-proposal__flex']}>
                <h3 className={style['production-proposal__h']}>所属プロダクションからの提案</h3>
                <p className={style['production-proposal__btn']}>
                  <a onClick={() => createOfferForCastRecommend(jobId, detail.cast?.userId)}>
                    提案条件からオファー作成
                  </a>
                </p>
              </div>
              <div className={style['production-proposal__introduction']}>
                <p className={style['production-proposal__introduction__h']}>キャスト紹介文</p>
                <p className={style['production-proposal__introduction__text']}>{detail.recommend?.myAppeal}</p>
              </div>
            </div>
            <div className={style['production-offer']}>
              <p className={style['production-offer__h']}>
                以下の条件でオファーを承ることができます。一度ご検討ください。
              </p>
              <table className={style['production-offer__table']}>
                {(detail.recommend?.workStartTime || detail.recommend?.workEndTime) && (
                  <tr>
                    {(detail.recommend.workStartTime && detail.recommend.workEndTime) && (
                      <th className={style['production-offer__table__th']} rowSpan={3}>
                        稼働日
                      </th>
                    )}
                    {(!detail.recommend.workStartTime || !detail.recommend.workEndTime) && (
                        <th className={style['production-offer__table__th']} rowSpan={2}>
                          稼働日
                        </th>
                    )}
                    {detail.recommend.workStartTime && (
                      <td className={style['production-offer__table__td1']}>開始日</td>
                    )}
                    {detail.recommend.workStartTime && (
                      <td className={style['production-offer__table__td2']}>
                        {moment(detail.recommend.workStartTime).format('YYYY/MM/DD　HH:mm')}
                      </td>
                    )}
                  </tr>
                )}
                {detail.recommend?.workEndTime && (
                  <tr>
                    <td className={style['production-offer__table__td1']}>終了日</td>
                    <td className={style['production-offer__table__td2']}>
                      {moment(detail.recommend.workEndTime).format('YYYY/MM/DD　HH:mm')}
                    </td>
                  </tr>
                )}
                {detail.recommend?.workTimeComment && (
                  <tr>
                    <td className={style['production-offer__table__td1']}>コメント</td>
                    <td
                      className={`${style['production-offer__table__td2']} ${style['production-offer__table__td2--left']}`}
                      style={{ wordWrap: 'break-word', maxWidth: '250px' }}
                    >
                      {detail.recommend.workTimeComment}
                    </td>
                  </tr>
                )}
                {(detail.recommend?.contractStartTime || detail.recommend?.contractEndTime) && (
                  <tr>
                    <th className={style['production-offer__table__th']} rowSpan={3}>
                      契約期間
                    </th>
                    {detail.recommend.contractStartTime && (
                      <td className={style['production-offer__table__td1']}>開始日</td>
                    )}
                    {detail.recommend.contractStartTime && (
                      <td className={style['production-offer__table__td2']}>
                        {moment(detail.recommend.contractStartTime).format('YYYY/MM/DD')}
                      </td>
                    )}
                  </tr>
                )}
                {detail.recommend?.contractEndTime && (
                  <tr>
                    <td className={style['production-offer__table__td1']}>終了日</td>
                    <td className={style['production-offer__table__td2']}>
                      {moment(detail.recommend.contractEndTime).format('YYYY/MM/DD')}
                    </td>
                  </tr>
                )}
                {detail.recommend?.contractPeriodComment && (
                  <tr>
                    <td className={style['production-offer__table__td1']}>コメント</td>
                    <td
                      className={`${style['production-offer__table__td2']} ${style['production-offer__table__td2--left']}`}
                      style={{ wordWrap: 'break-word', maxWidth: '250px' }}
                    >
                      {detail.recommend?.contractPeriodComment}
                    </td>
                  </tr>
                )}
                {detail.recommend?.wageProposal && (
                  <tr>
                    <th className={style['production-offer__table__th']} rowSpan={2}>
                      希望報酬
                    </th>
                    <td className={style['production-offer__table__td1']}>金額</td>
                    <td className={style['production-offer__table__td2']}>
                      {formatCurrency(detail.recommend?.wageProposal || 0)}円
                    </td>
                  </tr>
                )}
                {detail.recommend?.wageProposalComment && (
                  <tr>
                    <td className={style['production-offer__table__td1']}>コメント</td>
                    <td
                      className={`${style['production-offer__table__td2']} ${style['production-offer__table__td2--left']}`}
                      style={{ wordWrap: 'break-word', maxWidth: '250px' }}
                    >
                      {detail.recommend?.wageProposalComment}
                    </td>
                  </tr>
                )}
                {detail.recommend?.others && (
                  <tr>
                    <th className={style['production-offer__table__th']}>その他（留意事項など）</th>
                    <td className={style['production-offer__table__td1']}>コメント</td>
                    <td
                      className={`
                        ${style['production-offer__table__td2']} ${style['production-offer__table__td2--left']} ${style['production-offer__table__td2--border']}
                      `}
                      style={{ wordWrap: 'break-word', maxWidth: '250px' }}
                    >
                      {detail.recommend?.others}
                    </td>
                  </tr>
                )}
              </table>
            </div>
            <div className={style['production-answer']}>
              <h3 className={style['production-answer__h']}>所属プロダクションからの提案</h3>
              <div className={style['production-answer__box']}>
                <p className={style['production-answer__box__title']}>自己PR</p>
                <p className={style['production-answer__box__text']}>{detail.cast?.myAppeal}</p>
              </div>
              {(detail.recommend.video && detail.job?.movieCaption) && (
                <div className={style['production-answer__box']}>
                  <p className={style['production-answer__box__title']}>追加動画依頼</p>
                  <p className={style['production-answer__box__text-bold']}>{detail.job?.movieCaption}</p>
                  <p className={style['production-answer__box__video']}>
                    <video
                      ref={videoRef}
                      key={currentTime}
                      onEnded={() => setCurrentTime(Date.now())}
                      width="300"
                      height="150"
                      controls
                      muted
                      webkit-playsinline="webkit-playsinline"
                      playsInline
                      preload="auto"
                      loop
                    >
                      <source src={`/uploaded/${changeURLFile(detail.recommend?.video)}`} type="video/mp4" />
                      <source src={`/uploaded/${changeURLFile(detail.recommend?.video)}`} type="video/quicktime" />
                    </video>
                  </p>
                </div>
              )}

              {(detail.job?.movieCaption && detail.recommend?.videoUrl) && (
                <div className={style['production-answer__box']}>
                  <p className={style['production-answer__box__title']}>追加動画依頼</p>
                  <p className={style['production-answer__box__text-bold']}>{detail.job?.movieCaption}</p>
                  <a style={{color: '#51b8b9', textDecoration: 'underline' }}  href={detail.recommend?.videoUrl} target='_blank'>{detail.recommend?.videoUrl}</a>
                </div>
              )}
              {detail.job?.freeQuestion1 && (
                <div className={style['production-answer__box']}>
                  <p className={style['production-answer__box__title']}>{detail.job?.freeQuestion1}</p>
                  <p className={style['production-answer__box__text']}>{detail.recommend?.answer1}</p>
                </div>
              )}
              {detail.job?.freeQuestion2 && (
                <div className={style['production-answer__box']}>
                  <p className={style['production-answer__box__title']}>{detail.job?.freeQuestion2}</p>
                  <p className={style['production-answer__box__text']}>{detail.recommend?.answer2}</p>
                </div>
              )}
              {detail.job?.freeQuestion3 && (
                <div className={style['production-answer__box']}>
                  <p className={style['production-answer__box__title']}>{detail.job?.freeQuestion3}</p>
                  <p className={style['production-answer__box__text']}>{detail.recommend?.answer3}</p>
                </div>
              )}
              {detail.job?.freeQuestion4 && (
                <div className={style['production-answer__box']}>
                  <p className={style['production-answer__box__title']}>{detail.job?.freeQuestion4}</p>
                  <p className={style['production-answer__box__text']}>{detail.recommend?.answer4}</p>
                </div>
              )}
              {detail.job?.freeQuestion5 && (
                <div className={style['production-answer__box']}>
                  <p className={style['production-answer__box__title']}>{detail.job?.freeQuestion5}</p>
                  <p className={style['production-answer__box__text']}>{detail.recommend?.answer5}</p>
                </div>
              )}
              {detail.job?.picture1Caption && (
                <div className={style['production-answer__box']}>
                  <p className={style['production-answer__box__text-bold']}>画像1</p>
                  <p className={style['production-answer__box__text-bold']}>{detail.job?.picture1Caption}</p>
                  <p className={style['production-answer__box__pic']}>
                    <img src={`${image1Recommend}`} alt="" />
                  </p>
                </div>
              )}
              {detail.job?.picture2Caption && (
                <div
                  className={style['production-answer__box production-answer__box--last']}
                  style={{ fontSize: '14px' }}
                >
                  <p className={style['production-answer__box__text-bold']}>画像2</p>
                  <p className={style['production-answer__box__text-bold']}>{detail.job?.picture2Caption}</p>
                  <p className={style['production-answer__box__pic']}>
                    <img src={`${image2Recommend}`} alt="" />
                  </p>
                </div>
              )}
              <div className={style['button-area']}>
                <p className={style['production-proposal__btn']}>
                  <a
                    onClick={() => {
                      createOfferForCastRecommend(jobId, detail.cast.userId)
                    }}
                  >
                    提案条件からオファー作成
                  </a>
                </p>
                <p
                  className={`${style['production-proposal__btn']} ${style['production-proposal__btn_2']} ${proposal.reasonSendingProposal != null || detail?.recommend?.status == 1 ? style['btn-gray'] : ''
                    }`}
                >
                  <a
                    onClick={() => {
                      setShowModal(true)
                    }}
                  >
                    提案を見送る
                  </a>
                </p>
              </div>
            </div>
            {proposal.reasonSendingProposal != null && (
              <div className={style['proposal']}>
                <h3 className={`${style['production-answer__h']} ${style['proposal-header']}`}>見送り理由</h3>
                <div className={style['proposal-container']}>
                  <div className={style['proposal-title']}>提案の見送り理由</div>
                  <div className={style['proposal-content']}>{getProposalReason(proposal.reasonSendingProposal)}</div>
                  <div className={style['proposal-title']}>詳細な理由</div>
                  <div className={style['proposal-content']}>{proposal.detailedReason}</div>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
    </>
  )
}

export default CastRecommendRight
