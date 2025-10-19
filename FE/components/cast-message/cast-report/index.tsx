import React, { useState } from 'react'
import style from '../cast-post/style.module.css'
import { useRouter } from 'next/router'
import snsPostResource from 'services/snsPostResource'
import LoadingWave from '~/common/Loading/LoadingWave'

const Report = ({ jobType, detailData, listReport }: any) => {
  const router = useRouter()
  const [showLoading, setShowLoading] = useState(false)

  const changePage = (url: string) => {
    router.push(url)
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
      <div className={style['container']} style={{ marginBottom: '50px' }}>
        <div className={style['post-title']}>
          <p>投稿の報告</p>
        </div>
        <div>
          {listReport?.length == 0 ? (
            <div className={style['no-data']}>投稿の報告はまだありません</div>
          ) : (
            listReport?.map((item: any, index: number) => {
              return (
                <div
                  key={index}
                  className={style['post-item']}
                  onClick={() => {
                    changePage(
                      item?.status == 0
                        ? detailData.detailJob.jobType === 0
                          ? `/cast/post/report/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${item?.snsPostReportId}`
                          : `/cast/post/report/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${item?.snsPostReportId}`
                        : detailData.detailJob.jobType === 0
                        ? `/cast/post/report/${jobType}/detail/${detailData.detailJob.messages?.obj.subscriberId}/${item?.snsPostReportId}`
                        : `/cast/post/report/${jobType}/detail/${detailData.detailJob.messages?.obj.offerId}/${item?.snsPostReportId}`
                    )
                  }}
                >
                  <div className={style['post-item_name']}>{item?.name}</div>
                  {item?.status == 2 && (
                    <div className={[style['post-item_status'], style['status1']].join(' ')}>インサイト提出済</div>
                  )}
                </div>
              )
            })
          )}
        </div>
        <div className={style['btn-button_add']} onClick={handleAddReport}>
          投稿の報告
        </div>
      </div>
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default Report
