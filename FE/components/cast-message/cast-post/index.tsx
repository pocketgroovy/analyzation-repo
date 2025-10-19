import React from 'react'
import style from './style.module.css'
import { useRouter } from 'next/router'
import snsPostResource from 'services/snsPostResource'

const CastPost = ({ jobType, detailData, listPost }: any) => {
  const router = useRouter()

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleAddDraft = async () => {
    const id = detailData.detailJob.messages?.obj.jobId
    const modelId = detailData.detailJob.auth.obj.userId
    const result = await snsPostResource.addPostDraft(id, modelId)
    if (result.status == 200) {
      location.reload()
    }
  }

  return (
    <div className={style['container']}>
      <div className={style['post-title']}>
        <p>原稿の作成</p>
      </div>
      <div>
        {listPost?.length == 0 ? (
          <div className={style['no-data']}>原稿はまだありません</div>
        ) : (
          listPost?.map((item: any, index: number) => {
            return (
              <div
                key={index}
                className={style['post-item']}
                onClick={() => {
                  changePage(
                    detailData.detailJob.jobType === 0
                      ? `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${item?.snsPostDraftId}`
                      : `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${item?.snsPostDraftId}`
                  )
                }}
              >
                <div className={style['post-item_name']}>{item?.name}</div>
                {item?.status == 0 ? (
                  <div className={[style['post-item_status'], style['status2']].join(' ')}>未申請</div>
                ) : (
                  <div style={{ position: 'relative' }}>
                    {((item?.status == 2 || item?.status == 3 || item?.status == 4) && !item?.view) && (
                      <span className={style['dot']}></span>
                    )}
                    <div className={[style['post-item_status'], style['status1']].join(' ')}>申請済</div>
                  </div>
                )}
              </div>
            )
          })
        )}
      </div>
      <div className={style['btn-button_add']} onClick={handleAddDraft}>
        原稿を追加
      </div>
    </div>
  )
}

export default CastPost
