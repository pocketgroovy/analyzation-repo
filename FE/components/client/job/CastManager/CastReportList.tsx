import { useEffect, useState } from 'react'
import snsPostResource from 'services/snsPostResource'
import style from './cast-report.module.css'
import ReportDetail from './ReportDetail'

const CastReportList = ({ data, subscriber }: any) => {
  const [listReport, setListReport] = useState<any>()

  const fetchListReport = async () => {
    const result = await snsPostResource.getListReport(data?.job.id, subscriber.userId)
    if (result?.status == 200) {
      setListReport(result.data.data)
    }
  }

  useEffect(() => {
    fetchListReport()
  }, [data, subscriber])

  return (
    <>
      {listReport?.length == 0 ? (
        <div className={style['container-no-data']}>
          <div className={style['no-data_text']}>投稿報告はまだありません</div>
        </div>
      ) : (
        <div className={style['container']}>
          {listReport?.map((item: any, index: number) => {
            return <ReportDetail snsPostReportId={item.snsPostReportId} jobId={item.jobId} modelId={item.modelId} />
          })}
        </div>
      )}
    </>
  )
}

export default CastReportList
