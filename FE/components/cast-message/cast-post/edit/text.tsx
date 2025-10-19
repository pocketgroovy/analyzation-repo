import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'
import snsPostResource from 'services/snsPostResource'
import style from './style.module.css'
import nl2br from 'react-nl2br'

const EditCaption = ({ detailPostDraft }: any) => {
  const router = useRouter()
  const [showEdit, setShowEdit] = useState(false)
  const [caption, setCaption] = useState(detailPostDraft?.caption || '')

  const handleChangeCaption = (e: any) => {
    let value = e.target.value
    if (value[value.length - 1] === ' ' && value[value.length - 2] === ' ') {
      value = value.trim()
    }
    setCaption(value)
  }

  const handleSubmitDraft = async () => {
    const registrationForm = {
      id: detailPostDraft?.snsPostDraftId,
      caption,
    }

    const result = await snsPostResource.saveTextDraft(registrationForm)
    if (result?.status == 200) {
      location.reload()
    }
  }

  useEffect(() => {
    setCaption(detailPostDraft?.caption)
  }, [detailPostDraft?.caption])
  return (
    <div style={{ width: '100%', backgroundColor: '#f7f7fb' }}>
      {!showEdit ? (
        <>
          <div className={style['header']}>
            <div className={[style['header-content'], style['text']].join(' ')}>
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
              <div className={style['btn-text']}>投稿テキスト</div>
            </div>
            <div style={{ width: '50%' }} className={style['sp']}></div>
          </div>
          <div className={style['container']} style={{ width: '100%', padding: '30px 0' }}>
            <div className={style['body']}>
              <div className={[style['title'], style['caption']].join(' ')}>
                <p>投稿テキスト</p>
                <div
                  className={[style['btn-edit'], detailPostDraft?.status == 0 ? '' : style['disabled']].join(' ')}
                  onClick={() => setShowEdit(true)}
                >
                  編集
                </div>
              </div>
              <div className={style['caption-area']}>
                {detailPostDraft?.caption ? (
                  <div className={style['caption-area_text']}>{nl2br(detailPostDraft.caption)}</div>
                ) : (
                  <div className={style['caption-area_nodata']}>テキストはありません。</div>
                )}
              </div>
            </div>
            <div className={style['note']}>
              ハッシュタグやメンションタグも含めて記載してください。
              <br />
              ※絵文字は文字化けする可能性がございます。
            </div>
          </div>
        </>
      ) : (
        <>
          <div className={style['header']}>
            <div className={[style['header-content'], style['text']].join(' ')}>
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
              <div className={style['btn-text']}>投稿テキスト</div>
            </div>
            <div style={{ width: '50%' }} className={style['sp']}></div>
          </div>
          <div className={style['container']} style={{ width: '100%', padding: '30px 16px' }}>
            <div className={style['input-area']}>
              <textarea
                id="caption"
                name="caption"
                value={caption}
                default-text="--"
                onChange={handleChangeCaption}
              ></textarea>
              {!caption && (
                <label htmlFor="caption" className={style['text-area-placeholder']}>
                  テキストはハッシュタグも含めて記載してください。
                  <br />
                  ※絵文字は文字化けする可能性がございます。
                  <br />
                </label>
              )}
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

export default EditCaption
