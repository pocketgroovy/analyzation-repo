import React, { useEffect, useState } from 'react'
import ModalSettingVideo from '~/common/ModalSettingVideo/modal'
import Loading from '../../../common/Loading/Loading'; 
import style from './style.module.css'
import { useRouter } from 'next/router'
import { containsEmoji } from 'utils/constants'
import snsPostResource from 'services/snsPostResource'

export const isValidUrl = (url: string) => {
  const urlRegex = /^((https?:\/\/)?[\w-]+(\.[\w-]+)+\.?(:\d+)?(\/\S*)?)?$/
  if (url === '' || urlRegex.test(url)) {
    return true
  }
  return false
}

const EditVideo = ({ detailPostDraft }: any) => {
  const [loading, setLoading] = useState(false)
  const router = useRouter()
  const [selectedVideo, setSelectedVideo] = useState<any>()
  const [selectSettingVideo, setSelectSettingVideo] = useState(1)
  const [urlVideo, setUrlVideo] = useState(detailPostDraft?.videoUrl || '')
  const [openModal, setOpenModal] = useState(false)
  const [videoName, setVideoName] = useState(detailPostDraft?.videoName || '')

  const handleChangeFile = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file: File | undefined = e.target.files?.[0]
    const fileType = file?.name?.split('.')[1]
    if (file && ['video/mp4', 'video/quicktime'].includes(file.type)) {
      setSelectedVideo(file)
      setVideoName(`${file?.name}`)
    } else {
      alert('選択したファイルは動画ファイルではありません。')
    }
  }
  const checkDisabled = () => {
    if (
      (selectSettingVideo == 1 && selectedVideo && selectedVideo.size > 50*1024*1024) ||
      (selectSettingVideo == 2 && !isValidUrl(urlVideo.trim())) ||
      (selectSettingVideo == 2 && urlVideo.length == 0) ||
      (selectSettingVideo == 2 && urlVideo == ' ') ||
      (selectSettingVideo == 1 && !selectedVideo && !videoName) ||
      detailPostDraft?.status != 0 ||
      (isValidUrl(urlVideo.trim()) && containsEmoji(urlVideo)) 
    ) {
      return true
    }
    return false
  }

  const handleChangeVideoUrl = (e: any) => {
    let value = e.target.value
    if (value[value.length - 1] === ' ' && value[value.length - 2] === ' ') {
      value = value.trim()
    }
    setUrlVideo(value)
  }

  const isValidUrl = (url: string) => {
    const urlRegex = /^((https?:\/\/)?[\w-]+(\.[\w-]+)+\.?(:\d+)?(\/\S*)?)?$/
    if (url === '' || urlRegex.test(url)) {
      return true
    }
    return false
  }

  const handleSubmitDraft = async () => {
    if ((selectSettingVideo == 1 && !selectedVideo)) {
      router.back()
      return
    }
    const formData = new FormData()
    if (!urlVideo) {
      formData.append('video', selectedVideo)
    } else {
      formData.append('videoUrl', urlVideo.trim())
    }
    formData.append('id', detailPostDraft?.snsPostDraftId)
    try {
      setLoading(true);
      const result = await snsPostResource.saveVideoDraft(formData);
      if (result?.status === 200) {
        router.back();
      }
    } catch (error) {
      console.log(error)
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    if (selectSettingVideo == 1) {
      setUrlVideo('')
    } else {
      setVideoName('')
      setSelectedVideo(null)
    }
  }, [selectSettingVideo])

  useEffect(() => {
    if (detailPostDraft?.videoType) {
      const arrSplit = detailPostDraft?.videoUrl.split('/')
      const videoName = arrSplit[arrSplit.length - 1]
      setSelectSettingVideo(1)
      setVideoName(videoName)
    } else if (detailPostDraft?.videoType == null) {
      setSelectSettingVideo(1)
    } else {
      setSelectSettingVideo(2)
      setUrlVideo(detailPostDraft?.videoUrl)
    }
  }, [detailPostDraft?.videoUrl])

  return (
    <>
      <div style={{ width: '100%', backgroundColor: '#f7f7fb' }}>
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
            <div className={style['btn-text']}>動画</div>
          </div>
          <div style={{ width: '50%' }} className={style['sp']}></div>
        </div>
        <div className={style['container']} style={{ width: '100%', padding: '30px 0' }}>
          <div className={style['body']}>
            <div className={style['title']}>
              <p>投稿動画を設定する</p>
            </div>
            <div className={style['video-text']}>
              動画を掲載するには下記のいずれかの方法でアップロードしてください。
            </div>
            <div className={style['image-area']}>
              <div style={{ marginTop: '10px' }} className={style['video__radio']}>
                <div>
                  <input
                    id="urlNo"
                    value={1}
                    type="radio"
                    checked={selectSettingVideo == 1}
                    onChange={(e: any) => setSelectSettingVideo(e.target.value)}
                  />
                  <label style={{ color: '#000' }} htmlFor="urlNo" className={style['video__radio__label']}>
                    アルバムから選択<span style={{ color: '#e02020' }}>（50MB以下）</span>
                  </label>

                  {!selectedVideo && !videoName ? (
                    <div
                      className={style['upload-videofile']}
                      style={{
                        marginLeft: '16px',
                        marginTop: '10px',
                        display: selectSettingVideo == 2 ? 'none' : 'flex',
                      }}
                    >
                      <input
                        type="file"
                        id="videoupload"
                        accept="video/mp4,video/x-m4v,video/*"
                        style={{ display: 'none' }}
                        onChange={handleChangeFile}
                      />
                      <label htmlFor="videoupload" className={style['icon-select_fileVideo']}>
                        <img src="/images/client/video.png" />
                      </label>
                    </div>
                  ) : (
                    <>
                      <input
                        type="file"
                        id="videoupload"
                        accept="video/mp4,video/x-m4v,video/*"
                        style={{ display: 'none' }}
                        onChange={handleChangeFile}
                      />
                      <label htmlFor="videoupload">
                        <p className={style['video-name']}>{videoName}</p>
                      </label>
                      {selectedVideo && selectedVideo?.size > 50*1024*1024 && (
                        <p className={style['alert']}>※最大アップロードファイルサイズ：50MB</p>
                      )}
                    </>
                  )}
                </div>
                <div style={{ marginTop: '32px' }}>
                  <input
                    id="urlYes"
                    value={2}
                    type="radio"
                    checked={selectSettingVideo == 2}
                    onChange={(e: any) => setSelectSettingVideo(e.target.value)}
                  />
                  <label htmlFor="urlYes" style={{ color: '#000' }} className={style['video__radio__label']}>
                    ファイル転送サービスURL
                  </label>
                  <div className={style['url-note']}>
                    ※容量が大きいまたは、複数の動画を添付するにはこちらをご利用ください
                  </div>
                  {selectSettingVideo == 2 && (
                    <input
                      className={style['input-link']}
                      type="text"
                      value={urlVideo}
                      onChange={handleChangeVideoUrl}
                      placeholder="https://"
                    />
                  )}
                  {((!isValidUrl(urlVideo.trim()) && urlVideo != null) ||
                    (isValidUrl(urlVideo.trim()) && containsEmoji(urlVideo) && !urlVideo) ||
                    containsEmoji(urlVideo)) && <p className={style['error-url']}>※有効なURLを入力してください。</p>}
                </div>
              </div>
            </div>
            <div className={style['guide-video']}>
              <a onClick={() => setOpenModal(true)}>ファイル転送サービスご利用方法</a>
            </div>
          </div>
          <div className={style['btn']} style={{ backgroundColor: '#f7f7fb' }}>
            <div
              className={[style['btn-add'], checkDisabled() ? style['disabled'] : ''].join(' ')}
              onClick={handleSubmitDraft}
            >
              保存
              <Loading show={loading} />
            </div>
          </div>
        </div>
        <div className="footer-gray message-footer">© BIJIN&Co.</div>
      </div>
      {openModal && <ModalSettingVideo onClose={() => setOpenModal(false)} />}
    </>
  )
}

export default EditVideo
