import { useEffect, useState } from 'react'
import style from './cast-report.module.css'
import Lightbox from '~/ProfilePage/CoolLightbox'
import snsPostResource from 'services/snsPostResource'

const ReportDetail = ({ snsPostReportId, jobId, modelId }: any) => {
  const [files, setFiles] = useState<any[]>([])
  const [previewReport, setPreviewReport] = useState(false)
  const [previewInsight, setPreviewInsight] = useState(false)
  const [imageSelect, setImageSelect] = useState(-1)
  const [detailReport, setDetailReport] = useState<any>()

  const handleSelect = (index: number) => {
    setImageSelect(index)
  }

  const fetchDetailReport = async () => {
    const result = await snsPostResource.getDetailReport(snsPostReportId, jobId, modelId)
    if (result?.status == 200) {
      setDetailReport(result.data.data)
    }
  }

  const getImage = async (url: string) => {
    return await fetch(url).then((r) => r.blob())
  }

  const convertImage = async () => {
    const _images = [...files]

    for (let i = 0; i < detailReport?.imageInsightList.length; i++) {
      const file = await getImage(
        `/uploaded/postinsignt/${detailReport?.snsPostInsightId}/${detailReport?.imageInsightList[i]}`
      )
      _images.push({
        file: file,
        src: `/uploaded/postinsignt/${detailReport?.snsPostInsightId}/${detailReport?.imageInsightList[i]}`,
        alt: '',
      })
    }
    setFiles(_images)
  }

  useEffect(() => {
    if (detailReport?.imageInsightList.length != 0) {
      convertImage()
    }
  }, [detailReport?.imageInsightList])

  useEffect(() => {
    fetchDetailReport()
  }, [jobId, modelId])
  return (
    <>
      <div className={style['detail-report']}>
        <div className={style['report-title']}>【{detailReport?.name}】</div>
        <div className={style['post-link']}>
          {detailReport?.postUrl ? (
            <a href={detailReport?.postUrl} target="_blank">
              {detailReport?.postUrl}
            </a>
          ) : (
            <img
              onClick={() => {
                handleSelect(0)
                setPreviewReport(true)
              }}
              src={`/uploaded/postreport/${detailReport?.snsPostReportId}/${detailReport?.imageReportName}`}
            />
          )}
        </div>
        {/* {detailReport?.status == 1 && (
          <div className={style['no-insight']}>
            <p>インサイトの提出はありません</p>
          </div>
        )} */}
        {detailReport?.status == 2 && (
          <div className={style['insight-confirm']}>
            <a
              onClick={() => {
                handleSelect(0)
                setPreviewInsight(true)
              }}
            >
              インサイトを確認
            </a>
          </div>
        )}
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

export default ReportDetail
