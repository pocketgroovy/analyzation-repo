import { useRouter } from 'next/router'
import style from '../cast-post/edit/style.module.css'
import styles from './style.module.css'
import Lightbox from '~/ProfilePage/CoolLightbox'
import { useEffect, useState } from 'react'

const DetailReport = ({ jobType, detailData, detailReport }: any) => {
  const router = useRouter()
  const [previewReport, setPreviewReport] = useState(false)
  const [previewInsight, setPreviewInsight] = useState(false)
  const [imageSelect, setImageSelect] = useState(-1)
  const [files, setFiles] = useState<any[]>([])

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleSelect = (index: number) => {
    setImageSelect(index)
  }

  const handleResubmitReport = () => {
    changePage(
      detailData.detailJob.jobType === 0
        ? `/cast/post/report/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${detailReport?.snsPostReportId}`
        : `/cast/post/report/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${detailReport?.snsPostReportId}`
    )
  }

  const getImage = async (url: string) => {
    return await fetch(url).then((r) => r.blob())
  }

  const convertImage = async () => {
    const _images = [...files]

    for (let i = 0; i < detailReport?.imageInsightList.length; i++) {
      const file = await getImage(`/uploaded/postinsignt/${detailReport?.snsPostInsightId}/${detailReport?.imageInsightList[i]}`)
      _images.push({ file: file, src: `/uploaded/postinsignt/${detailReport?.snsPostInsightId}/${detailReport?.imageInsightList[i]}`, alt: '' })
    }
    setFiles(_images)
  }

  useEffect(() => {
    if (detailReport?.imageInsightList.length != 0) {
      convertImage()
    }
  }, [detailReport?.imageInsightList])

  return (
    <>
      <div style={{ width: '100%', backgroundColor: '#f7f7fb' }} className={style['sp']}>
        <div className={style['header']}>
        <div style={{ width: '67%', display: 'flex', justifyContent: 'space-between' }}>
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
            <div className={style['btn-text']} style={{ fontFamily: 'HiraginoSans-W4' }}>
              投稿の報告
            </div>
          </div>
          <div style={{ width: '50%' }}></div>
        </div>
        <div className={style['container']} style={{ width: '100%', padding: '30px 0' }}>
          <div className={styles['sample']}>
            <a href="https://cast-guide.cloudcasting.jp/offer/insight/" target="_blank">
              提出物のサンプルはこちら
            </a>
          </div>
          <div className={style['body']} style={{ paddingBottom: '30px' }}>
            <div className={style['title']}>
              <p>{detailReport?.name}</p>
            </div>
            <div className={styles['detail']}>
              {detailReport?.postUrl ? (
                <>
                  <div className={styles['detail-url']}>投稿URL：</div>
                  <div>
                    <a className={styles['detail-url_info']} href={detailReport?.postUrl}>
                      {detailReport?.postUrl}
                    </a>
                  </div>
                </>
              ) : (
                <>
                  <div className={styles['detail-url']}>画像で報告</div>
                  <img 
                    onClick={() => {
                      handleSelect(0)
                      setPreviewReport(true)
                    }}
                    className={styles['detail-image']} 
                    src={`/uploaded/postreport/${detailReport?.snsPostReportId}/${detailReport?.imageReportName}`} 
                    alt="" />
                </>
              )}
              {detailReport?.status != 2 && (
                <div className={styles['detail-copy']} onClick={handleResubmitReport}>
                  投稿報告を間違えた場合はこちら≫
                </div>
              )}
            </div>
            <div className={style['btn']} style={{ padding: '16px' }}>
              {(detailReport?.status == 1 || detailReport?.status == 0) && (
                <div
                  className={style['btn-add']}
                  onClick={() => {
                    changePage(
                      detailData.detailJob.jobType === 0
                        ? `/cast/post/completion/insight/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${detailReport?.snsPostReportId}`
                        : `/cast/post/completion/insight/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${detailReport?.snsPostReportId}`
                    )
                  }}
                >
                  この投稿のインサイトを提出
                </div>
              )}
              {detailReport?.status == 2 && (
                <>
                  <div
                    className={style['btn-add']}
                    onClick={() => {
                      handleSelect(0)
                      setPreviewInsight(true)
                    }}
                  >
                    提出したインサイトの確認
                  </div>
                  <div style={{ marginTop: '40px' }}>
                    <a
                      className={styles['resubmit-insight']}
                      onClick={() => {
                        changePage(
                          detailData.detailJob.jobType === 0
                            ? `/cast/post/completion/insight/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${detailReport?.snsPostReportId}`
                            : `/cast/post/completion/insight/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${detailReport?.snsPostReportId}`
                        )
                      }}
                    >
                      インサイトの再提出≫
                    </a>
                  </div>
                </>
              )}
            </div>
          </div>
        </div>
        <div className="footer-gray message-footer">© BIJIN&Co.</div>
      </div>
      {previewInsight && (
        <Lightbox
          currentImageIndex={imageSelect}
          setCurrentIndex={setImageSelect}
          isOpen={imageSelect > -1}
          onClose={() => {
            setImageSelect(-1)
            setPreviewInsight(false)
          }}
          images={files}
        />
      )}
      {previewReport && (
        <Lightbox
          currentImageIndex={imageSelect}
          setCurrentIndex={setImageSelect}
          isOpen={imageSelect > -1}
          onClose={() => {
            setImageSelect(-1)
            setPreviewReport(false)
          }}
          images={[
            {
              src: `/uploaded/postreport/${detailReport?.snsPostReportId}/${detailReport?.imageReportName}`,
              alt: '',
            },
          ]}
        />
      )}
    </>
  )
}

export default DetailReport
