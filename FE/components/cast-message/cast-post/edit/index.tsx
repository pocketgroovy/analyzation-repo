import React, { useState } from 'react'
import ModalConfirm from '~/common/ModalConfirm'
import style from './style.module.css'
import { useRouter } from 'next/router'
import snsPostResource from 'services/snsPostResource'
import LoadingWave from '~/common/Loading/LoadingWave'

const PostEdit = ({ jobType, detailData, detailPostDraft }: any) => {
  const router = useRouter()
  const [openModalRegister, setOpenModalRegister] = useState(false)
  const [openModalDelete, setOpenModalDelete] = useState(false)
  const [showLoading, setShowLoading] = useState(false)

  const changePage = async (url: string) => {
      router.push(url)

  }
  const handleDelete = async () => {
    const result = await snsPostResource.deletePostDraft(
      detailPostDraft.snsPostDraftId,
      detailPostDraft.jobId,
      detailPostDraft.modelId
    )
    if (result?.status == 200) {
      setOpenModalDelete(false)
      router.back()
    }
  }
  const handleSubmitDraft = async () => {
    setShowLoading(true)
    const result = await snsPostResource.registerPostDraft(detailPostDraft.snsPostDraftId)
    setShowLoading(false)
    if (result?.status == 200) {
      router.back()
    }
  }
  const checkEnabled = () => {
    if (
      detailPostDraft?.status == 0 &&
      (detailPostDraft?.videoUrl ||
        detailPostDraft?.videoName ||
        detailPostDraft?.caption ||
        detailPostDraft?.imageList.length != 0)
    )
      return true
    return false
  }

  return (
    <div style={{ width: '100%', backgroundColor: '#f7f7fb' }}>
      <div className={style['header']}>
        <div className={[style['header-content'], style['draft-name']].join(' ')}>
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
          <div className={style['btn-text']}>{detailPostDraft?.name}</div>
        </div>
        <div style={{ width: '50%' }} className={style['sp']}></div>
      </div>
      <div className={style['container']} style={{ width: '100%' }}>
        <div className={style['option-area']}>
          <div
            className={style['option-item']}
            onClick={() => {
              changePage(
                detailData.detailJob.jobType === 0
                  ? `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${detailPostDraft?.snsPostDraftId}/image`
                  : `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${detailPostDraft?.snsPostDraftId}/image`
              )
            }}
          >
            <div className={style['option-item-name']}>画像</div>
            {detailPostDraft?.imageList.length != 0 && <div className={style['option-item-status']}>設定済</div>}
          </div>
          <div
            className={style['option-item']}
            onClick={() => {
              changePage(
                detailData.detailJob.jobType === 0
                  ? `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${detailPostDraft?.snsPostDraftId}/movie`
                  : `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${detailPostDraft?.snsPostDraftId}/movie`
              )
            }}
          >
            <div className={style['option-item-name']}>動画</div>
            {(detailPostDraft?.videoUrl || detailPostDraft?.videoName) && (
              <div className={style['option-item-status']}>設定済</div>
            )}
          </div>
          <div
            className={style['option-item']}
            onClick={() => {
              changePage(
                detailData.detailJob.jobType === 0
                  ? `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${detailPostDraft?.snsPostDraftId}/text`
                  : `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${detailPostDraft?.snsPostDraftId}/text`
              )
            }}
          >
            <div className={style['option-item-name']}>投稿テキスト</div>
            {detailPostDraft?.caption && <div className={style['option-item-status']}>設定済</div>}
          </div>
          <div
            className={style['option-item']}
            onClick={() => {
              changePage(
                detailData.detailJob.jobType === 0
                  ? `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${detailPostDraft?.snsPostDraftId}/note`
                  : `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${detailPostDraft?.snsPostDraftId}/note`
              )
            }}
          >
            <div className={style['option-item-name']}>備考</div>
            {detailPostDraft?.note && <div className={style['option-item-status']}>設定済</div>}
          </div>
          <div
            className={style['option-item']}
            onClick={async () => {
              await snsPostResource.updateDraftView(detailPostDraft.snsPostDraftId, true)
              changePage(
                detailData.detailJob.jobType === 0
                  ? `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}/${detailPostDraft?.snsPostDraftId}/reply`
                  : `/cast/post/draft/${jobType}/${detailData.detailJob.messages?.obj.offerId}/${detailPostDraft?.snsPostDraftId}/reply`
              );
            }}
          >
            <div className={style['option-item-name']}>クライアントからの回答</div>
            {(detailPostDraft?.status == 2 || detailPostDraft?.status == 3 || detailPostDraft?.status == 4) && (
              <div style={{ position: 'relative' }}>
                <span className={ detailPostDraft?.isView ? '' :style['dot'] }></span>
                <div className={style['option-item-status1']}>回答あり</div>
              </div>
            )}
          </div>
        </div>
        <div className={style["btn"]}>
          <div
            className={[style['btn-add'], checkEnabled() ? '' : style['add-disabled']].join(' ')}
            onClick={() => setOpenModalRegister(true)}
          >
            投稿原稿を申請する
          </div>
        </div>
        <div className={style["btn"]} style={{ marginTop: '20px' }}>
          <div
            className={[style['btn-delete'], detailPostDraft?.status == 0 ? '' : style['delete-disabled']].join(' ')}
            onClick={() => setOpenModalDelete(true)}
          >
            この原稿を削除する
          </div>
        </div>
      </div>
      <div className="footer-gray message-footer draft-footer">© BIJIN&Co.</div>
      {openModalRegister && (
        <ModalConfirm
          text={'この原稿を申請しますか？'}
          onClose={() => setOpenModalRegister(false)}
          onClick={handleSubmitDraft}
        />
      )}
      {openModalDelete && (
        <ModalConfirm
          text={'この原稿を削除します。本当によろしいですか？'}
          onClose={() => setOpenModalDelete(false)}
          onClick={handleDelete}
        />
      )}
      {showLoading && <LoadingWave show={showLoading} />}
    </div>
  )
}

export default PostEdit
