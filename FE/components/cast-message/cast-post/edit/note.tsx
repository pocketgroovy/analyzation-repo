import React, { useEffect, useState } from 'react'
import style from './style.module.css'
import { useRouter } from 'next/router'
import snsPostResource from 'services/snsPostResource'
import nl2br from 'react-nl2br'

const EditNote = ({ detailPostDraft }: any) => {
  const router = useRouter()
  const [showEdit, setShowEdit] = useState(false)
  const [note, setNote] = useState(detailPostDraft?.note || '')

  const handleChangeNote = (e: any) => {
    let value = e.target.value
    if (value[value.length - 1] === ' ' && value[value.length - 2] === ' ') {
      value = value.trim()
    }
    setNote(value)
  }

  const handleSubmitDraft = async () => {
    const registrationForm = {
      id: detailPostDraft?.snsPostDraftId,
      note,
    }

    const result = await snsPostResource.saveNoteDraft(registrationForm)
    if (result?.status == 200) {
      location.reload()
    }
  }

  useEffect(() => {
    setNote(detailPostDraft?.note)
  }, [detailPostDraft?.note])

  return (
    <div style={{ width: '100%', backgroundColor: '#f7f7fb' }}>
      {!showEdit ? (
        <>
          <div className={style['header']}>
            <div className={style['header-content']}>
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
              <div className={style['btn-text']}>備考</div>
            </div>
            <div style={{ width: '50%' }} className={style['sp']}></div>
          </div>
          <div className={style['container']} style={{ padding: '30px 0', width: '100%' }}>
            <div className={style['body']}>
              <div className={[style['title'], style['caption']].join(' ')}>
                <p>備考</p>
                <div
                  className={[style['btn-edit'], detailPostDraft?.status == 0 ? '' : style['disabled']].join(' ')}
                  onClick={() => setShowEdit(true)}
                >
                  編集
                </div>
              </div>
              <div className={style['caption-area']}>
                {detailPostDraft?.note ? (
                  <div className={style['caption-area_text']}>{nl2br(detailPostDraft?.note)}</div>
                ) : (
                  <div className={style['caption-area_nodata']}>投稿に関する備考はありません。</div>
                )}
              </div>
            </div>
            <div className={style['note']}>
              投稿に関する備考がございましたら
              <br />
              自由に記載してください。
            </div>
          </div>
        </>
      ) : (
        <>
          <div className={style['header']}>
            <div className={style['header-content']}>
              <div className={style['btn-header']}>
                <img
                  onClick={() => {
                    location.reload()
                  }}
                  src="/images/model/icon_back_toleft_black.png"
                  className={style['btn-image']}
                />
                <span
                  className={style['btn-back']}
                  onClick={() => {
                    location.reload()
                  }}
                >
                  戻る
                </span>
              </div>
              <div className={style['btn-text']}>備考</div>
            </div>
            <div style={{ width: '50%' }} className={style['sp']}></div>
          </div>
          <div className={style['container']} style={{ width: '100%', padding: '30px 16px' }}>
            <div className={style['input-area']}>
              <textarea
                id="note"
                name="note"
                value={note}
                default-text="--"
                onChange={handleChangeNote}
              ></textarea>
              {!note && <label htmlFor="note" className={style["text-area-placeholder"]}>
              投稿に関する備考がございましたら<br />
              自由に記載してください。<br />
              <br/>
              例）動画は◯枚目に投稿予定です。"
              </label>}
            </div>
            <div className={style['btn']} style={{ backgroundColor: '#f7f7fb' }}>
              <div
                className={style['btn-add']}
                onClick={handleSubmitDraft}
              >
                編集完了
              </div>
            </div>
          </div>
        </>
      )}
      <div className="footer-gray message-footer">© BIJIN&Co.</div>
    </div>
  )
}

export default EditNote
