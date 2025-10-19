import { useRouter } from 'next/router'
import { useState } from 'react'
import snsPostResource from 'services/snsPostResource'
import { convertDateToJp } from 'utils/jobConstant/draft'
import LoadingWave from '~/common/Loading/LoadingWave'
import style from './style.module.css'
import nl2br from 'react-nl2br'

const ClientReply = ({ jobType, detailData, detailPostDraft }: any) => {
  const router = useRouter()
  const [showLoading, setShowLoading] = useState(false)

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleCopyDraft = async () => {
    const result = await snsPostResource.copyPostDraft(
      detailPostDraft?.snsPostDraftId,
      detailPostDraft?.jobId,
      detailPostDraft?.modelId
    )
    if (result.status == 200) {
      changePage(
        detailData.detailJob.jobType === 0
          ? `/cast/post/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}`
          : `/cast/post/${jobType}/${detailData.detailJob.messages?.obj.offerId}`
      )
    }
  }

  const checkShowTime = () => {
    if (detailPostDraft?.requestStartTime && detailPostDraft?.requestStartTime) return true
    return false
  }

  const handleAddReport = async () => {
    setShowLoading(true)
    const id = detailData.detailJob.messages?.obj.jobId
    const modelId = detailData.detailJob.auth.obj.userId
    const result = await snsPostResource.addReport(id, modelId)
    setShowLoading(false)
    if (result?.status == 200) {
      const listReport = result.data.data
      const newReport = listReport[listReport?.length - 1]
      changePage(
        detailData.detailJob.jobType === 0
          ? `/cast/post/report/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${newReport?.snsPostReportId}`
          : `/cast/post/report/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${newReport?.snsPostReportId}`
      )
    }
  }

  return (
    <>
      <div style={{ width: '100%', backgroundColor: '#f7f7fb' }}>
        <div className={style['header']}>
          <div className={[style['header-content'], style['client-reply']].join(' ')}>
            <div className={style['btn-header']}>
              <img
                onClick={() => {
                  router.back()
                }}
                src="/images/model/icon_back_toleft_black.png"
                className={style['btn-image']}
              />
              <span
                className={style['btn-back']}
                onClick={() => {
                  router.back()
                }}
              >
                戻る
              </span>
            </div>
            <div
              style={{ borderBottom: 'none' }}
              className={[style['btn-text'], style['title'], style['ml3']].join(' ')}
            >
              クライアントからの回答
            </div>
          </div>
          <div style={{ width: '50%' }} className={style['sp']}></div>
        </div>
        <div className={style['container']} style={{ width: '100%', padding: '30px 0' }}>
          <div className={style['body']}>
            <div className={style['title']}>
              <p>クライアントからの回答</p>
            </div>
            <div className={style['caption-area']}>
              {detailPostDraft?.status == 0 || detailPostDraft?.status == 1 ? (
                <div className={style['caption-area_nodata']}>クライアントからの回答はありません。</div>
              ) : (
                <div className={style['caption-area_text']}>
                  {detailPostDraft?.status == 2 && (
                    <div className={[style['reply-status'], style['status3']].join(' ')}>確認完了（修正なし）</div>
                  )}
                  {detailPostDraft?.status == 3 && (
                    <>
                      <div className={[style['reply-status'], style['status1']].join(' ')}>修正依頼（再提出）</div>
                      {detailPostDraft?.editRequest ? (
                        <div className={style['reply-content']}>{nl2br(detailPostDraft?.editRequest)}</div>
                      ) : (
                        ''
                      )}
                    </>
                  )}
                  {detailPostDraft?.status == 4 && (
                    <>
                      <div className={[style['reply-status'], style['status2']].join(' ')}>修正依頼（再提出不要）</div>
                      {detailPostDraft?.editRequest ? (
                        <div className={style['reply-content']}>{nl2br(detailPostDraft?.editRequest)}</div>
                      ) : (
                        ''
                      )}
                    </>
                  )}

                  <div className={style['reply-date']}>
                    {detailPostDraft?.status == 3 && (
                      <>
                        <div className={style['reply-date_title']}>再提出が必要です。</div>
                        <p className={style['reply-time']}>
                          修正依頼内容を確認し、修正の上期日に余裕を持って、再度下書きの申請を行なってください。
                        </p>
                      </>
                    )}
                    {detailPostDraft?.status == 4 && (
                      <>
                        <div className={style['reply-date_title']}>再提出は不要です。</div>
                        <p className={style['reply-time']}>
                          修正依頼内容を確認し、修正の上期日を守って投稿してください。
                          <br />
                          投稿が完了したら忘れずに投稿の報告をしましょう。
                        </p>
                      </>
                    )}
                    {detailPostDraft?.status == 2 && (
                      <>
                        <div className={style['reply-date_title']}>修正箇所はございません。</div>
                        <p className={style['reply-time']}>
                          そのままの内容で、期日を守って投稿してください。
                          <br />
                          投稿が完了したら忘れずに投稿の報告をしましょう。
                        </p>
                      </>
                    )}
                    {detailPostDraft?.status == 3 && checkShowTime() && (
                      <div className={style['reply-date_title']}>提出期日</div>
                    )}
                    {detailPostDraft?.status == 4 && checkShowTime() && (
                      <div className={style['reply-date_title']}>投稿期間</div>
                    )}
                    {detailPostDraft?.status == 2 && checkShowTime() && (
                      <div className={style['reply-date_title']}>投稿期日</div>
                    )}
                    {checkShowTime() && (
                      <div className={style['reply-time']}>
                        {convertDateToJp(detailPostDraft?.requestStartTime)} から <br />{' '}
                        {convertDateToJp(detailPostDraft?.requestEndTime)} まで
                      </div>
                    )}
                    {detailPostDraft?.status == 3 && (
                      <>
                        <div className={[style['btn'], style['copy-draft']].join(' ')}>
                          <div className={style['btn-add']} onClick={handleCopyDraft}>
                            下書きをコピーして作成
                          </div>
                        </div>
                        <div className={[style['note'], style['note1']].join(' ')}>
                          ※画像・動画はコピーされませんので再度入力してください。
                        </div>
                      </>
                    )}
                    {(detailPostDraft?.status == 2 || detailPostDraft?.status == 4) && (
                      <div className={style['redirect-report']}>
                        <p onClick={handleAddReport}>投稿の報告はこちら</p>
                      </div>
                    )}
                  </div>
                </div>
              )}
            </div>
          </div>
        </div>
        <div className="footer-gray message-footer">© BIJIN&Co.</div>
      </div>
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default ClientReply
