import style from './style.module.css'
import Image from 'next/image'
import moment from 'moment'
import Link from 'next/link'
import {
  addJobStatusText,
  edit,
  jobStatusDisplayValue,
  jobStatusGuideTextValue,
  openJobReportPage,
  setStatusBarImg,
} from 'utils/jobConstant'
import { useState, useEffect } from 'react'
import SettlementDetailModal from './Modal/SettlementDetailModal'

export type recommendCast = {
  bmsImageHash1: any
  productImage: any
  productName: any
  seenFlag: any
  status: any
  userId: any
  userName: any
}

const OfferHead = ({ data }: any) => {
  const [open, setOpen] = useState(false)

  const checkAnnounced = () => {
    const now = new Date().getTime()
    let inputTime = 0
    const weekTime = 8 * 24 * 60 * 60 * 1000
    if (data?.job?.selectionAnnouncement) inputTime = data.job.selectionAnnouncement
    if (now > inputTime + weekTime) return false
    return true
  }

  const checkJudgementStatus = () => {
    const castRecommendList = data?.castRecommendList ?? []
    if (castRecommendList.length > 0) {
      const judgements = castRecommendList.filter((cast: recommendCast) => cast.status == 0) // status = 0: 未判定
      if (judgements.length > 0) {
        return true
      }
    }
    return false
  }

  return (
    <>
      <div className={style['offer-head-project-frame']}>
        <div className={style['offer-head-project']}>
          <div className={style['offer-head-project__col1']}>
            <div className={style['offer-head-project__projectType']}>
              {data.job.jobType === 0 && (
                <span className={style['offer-head-project__projectType--recruitment']}>募集</span>
              )}
              {data.job.jobType === 1 && (
                <span className={style['offer-head-project__projectType--nomination']}>指名</span>
              )}
            </div>
            <div className={style['offer-head-project__projectName']}>
              <a
                className={`${style['offer-head-project__projectName--name']} ${
                  data.job?.jobType === 0 ? style['bosyu'] : style['simei']
                } `}
              >
                {data.job.jobName}
              </a>
            </div>
          </div>
          <div className={style['offer-head-project__col2']}>
            <div className={style['offer-head-project__status']}>
              <div className={style['offer-head-project__status--projectType']}>
                <p id="jobStatus" className={style[addJobStatusText(data.job)]}>
                  {jobStatusDisplayValue[data.job.jobStatusCode]}
                </p>
                {data.job.jobType === 0 && (
                  <div className={style['offer-head-project__status--balloon-recruitment']}>
                    {jobStatusGuideTextValue[data.job.jobStatusCode]}
                  </div>
                )}
                {data.job.jobType === 1 && (
                  <div className={style['offer-head-project__status--balloon-nomination']}>
                    {jobStatusGuideTextValue[data.job.jobStatusCode]}
                  </div>
                )}
                <div className={style['offer-head-project__status--status']}>
                  <Image src={`/images/client/status/${setStatusBarImg(data.job)}`} width={368} height={4} alt="" />
                  <table className={style['offer-head-project__period']}>
                    {data.job.jobType === 0 && (
                      <tr className={style['offer-head-project__period--period']}>
                        <td className={style['offer-head-project__period--item1']}>掲載</td>
                        <td className={style['offer-head-project__period--item2']}>締切</td>
                        <td className={style['offer-head-project__period--item3']}>実施</td>
                      </tr>
                    )}
                    {data.job.jobType === 1 && (
                      <tr className={style['offer-head-project__period--period']}>
                        <td className={style['offer-head-project__period--item1']}>オファー開始</td>
                        <td className={style['offer-head-project__period--item2']}>オファー終了</td>
                        <td className={style['offer-head-project__period--item3']}>実施</td>
                      </tr>
                    )}
                    <tr
                      className={`${style['offer-head-project__period--periodDay']} ${
                        data.job?.jobType === 0 ? style['bosyu'] : style['simei']
                      } `}
                    >
                      <td className={style['offer-head-project__period--item4']}>
                        {moment(data.job.recruitmentStartDatetime).format('MM/DD')}
                      </td>
                      <td className={style['offer-head-project__period--item5']}>
                        {moment(data.job.recruitmentEndDatetime).format('MM/DD')}
                      </td>
                      <td className={style['offer-head-project__period--item6']}>
                        {moment(data.job.workStartDatetime).format('MM/DD')}
                      </td>
                    </tr>
                  </table>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
      {(data.job?.jobStatusCode === 1 || data.job?.jobStatusCode === 4) && (
        <div className={style['offer-head-btn']}>
          <Link href={edit(data.job, false)}>
            <a className={`${style['bnr']} ${data.job?.jobStatusCode === 4 ? style['disabled'] : ''}`}>編集</a>
          </Link>
        </div>
      )}
      {!(
        data.job?.jobStatusCode == 1 ||
        data.job?.jobStatusCode == 2 ||
        data.job?.jobStatusCode == 3 ||
        data.job?.jobStatusCode == 4 ||
        data.job?.jobStatusCode == 10 ||
        data.job?.jobStatusCode == 11 ||
        data.job?.jobStatusCode == 13 ||
        data.job?.jobStatusCode == 14
      ) && (
        <div
          className={`${style['offer-head-btn']} ${style['offer-head-btn-flex']}`}
          style={{ alignItems: 'baseline' }}
        >
          {checkAnnounced() && checkJudgementStatus() ? (
            <div className={style['alert-text']}>
              プロダクションからの提案が届いています。確認して回答してください。
            </div>
          ) : (
            <div />
          )}
          <div style={{ display: 'flex', alignItems: 'center' }}>
            {data.job?.jobType === 1 && (
              <div className={style['caution-message']}>
                起用しないキャストが居る場合は人数をご確認のうえ決済へ進んでください
              </div>
            )}
            <a
              style={{ cursor: 'pointer' }}
              className={`${style['bnr']} ${
                !(data.job.subscriberUnsettlementFlag || data.job.offerUnsettlementFlag) ? style['disabled'] : ''
              }`}
              onClick={() => {
                if (data.job.subscriberUnsettlementFlag || data.job.offerUnsettlementFlag) {
                  setOpen(!open)
                }
              }}
            >
              決済へ進む
            </a>
          </div>
        </div>
      )}
      {data.job?.jobStatusCode === 10 && (
        <div className={`${style['offer-head-btn']} ${style['offer-head-btn-flex']}`}>
          {checkAnnounced() && checkJudgementStatus() ? (
            <div className={style['alert-text']}>
              プロダクションからの提案が届いています。確認して回答してください。
            </div>
          ) : (
            <div />
          )}
          <a
            className={`${style['bnr']} ${!(data.job?.jobStatusCode === 10) ? style['disabled'] : ''}`}
            onClick={() => openJobReportPage(data.job)}
          >
            評価を入力
          </a>
        </div>
      )}
      {(data.job?.jobStatusCode == 2 ||
        data.job?.jobStatusCode == 3 ||
        data.job?.jobStatusCode == 11 ||
        data.job?.jobStatusCode == 13 ||
        data.job?.jobStatusCode == 14) && (
        <div className={`${style['offer-head-btn']} ${style['offer-head-btn-flex']}`}>
          {checkAnnounced() && checkJudgementStatus() ? (
            <div className={style['alert-text']}>
              プロダクションからの提案が届いています。確認して回答してください。
            </div>
          ) : (
            <div />
          )}
          <label className={`${style['bnr']} ${style['disabled']}`}>完了</label>
        </div>
      )}
      {open && <SettlementDetailModal data={data} open={open} onClose={() => setOpen(false)} />}
    </>
  )
}

export default OfferHead
