import { useRouter } from 'next/router'
import React, { useEffect, useState } from 'react'
import snsPostResource from 'services/snsPostResource'
import { containsEmoji } from 'utils/constants'
import LoadingWave from '~/common/Loading/LoadingWave'
import ModalConfirm from '~/common/ModalConfirm'
import ModalFinish from '~/common/ModalFinish'
import style from '../cast-post/edit/style.module.css'

const ReportPage = ({ jobType, detailData }: any) => {
  const router = useRouter()
  const snsPostReportId = router?.query?.id
  const [showLoading, setShowLoading] = useState(false)
  const [selectedImage, setSelectedImage] = useState<any>()
  const [radioSelect, setRadioSelect] = useState(2)
  const [urlReport, setUrlReport] = useState('')
  const [openModalConfirm, setOpenModalConfirm] = useState(false)
  const [openModalFinish, setOpenModalFinish] = useState(false)
  const [previewImg, setPreviewImg] = useState<any>()

  const handleChangeFile = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file: File | undefined = e.target.files?.[0]
    if (file && file.size > 5*1024*1024) {
      alert('選択したファイルは画像ファイルではありません、またはサイズは5MB以上です。')
    } else if (file && !['image/png', 'image/jpg', 'image/jpeg'].includes(file.type)) {
      alert('選択したファイルは画像ファイルではありません。')
    } else if(file && ['image/png', 'image/jpg', 'image/jpeg'].includes(file.type)) {
      setPreviewImg(URL.createObjectURL(file))
      setSelectedImage(file)
    }
    e.target.value = '';
  }
  const checkDisabled = () => {
    if (
      (radioSelect == 1 && selectedImage && selectedImage.size > 50e6) ||
      (radioSelect == 2 && !isValidUrl(urlReport.trim())) ||
      (radioSelect == 2 && urlReport.length == 0) ||
      (radioSelect == 2 && urlReport == ' ') ||
      (radioSelect == 1 && !selectedImage) ||
      containsEmoji(urlReport) ||
      (radioSelect == 1 && selectedImage && !selectedImage.type.match('image.*'))
    ) {
      return true
    }
    return false
  }

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleChangeUrl = (e: any) => {
    let value = e.target.value
    if (value[value.length - 1] === ' ' && value[value.length - 2] === ' ') {
      value = value.trim()
    }
    setUrlReport(value)
  } 

  const isValidUrl = (url: string) => {
    const urlRegex = /^((https?:\/\/)?[\w-]+(\.[\w-]+)+\.?(:\d+)?(\/\S*)?)?$/
    if (url === '' || urlRegex.test(url)) {
      return true
    }
    return false
  }

  const handleRegisterReport = async () => {
    setShowLoading(true)
    const formData = new FormData()
    formData.append('snsPostReportId', snsPostReportId + '')
    if (urlReport) {
      formData.append('postUrl', urlReport.trim())
    } else {
      formData.append('imageReport', selectedImage)
    }

    const result = await snsPostResource.registerReport(formData)
    setShowLoading(false)
    if (result?.status == 200) {
      setOpenModalConfirm(false)
      setOpenModalFinish(true)
    }
  }

  useEffect(() => {
    if (radioSelect == 1) {
      setUrlReport('')
    } else {
      setSelectedImage(null)
    }
  }, [radioSelect])
  return (
    <>
      <div style={{ width: '100%', backgroundColor: '#f7f7fb' }} className={style['sp']}>
        <div className={style['header']}>
          <div className={[style['header-content'], style['report-setting']].join(' ')}>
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
          <div className={style['body']} style={{ paddingBottom: '30px' }}>
            <div className={style['title']}>
              <p>投稿の報告</p>
            </div>
            <div className={style['image-area']}>
              <div style={{ marginTop: '33px' }} className={style['video__radio']}>
                <div style={{ marginBottom: '32px' }}>
                  <input
                    id="urlYes"
                    value={2}
                    type="radio"
                    checked={radioSelect == 2}
                    onChange={(e: any) => setRadioSelect(e.target.value)}
                  />
                  <label htmlFor="urlYes" className={[style['video__radio__label'], style['report-select']].join(' ')}>
                    URLで報告
                  </label>
                  {radioSelect == 2 && (
                    <div>
                      <input
                        className={style['input-link']}
                        type="text"
                        value={urlReport}
                        onChange={handleChangeUrl}
                        placeholder="https://www.instagram.com/p/〇〇"
                      />
                    </div>
                  )}
                  {((!isValidUrl(urlReport.trim()) && urlReport.length != 0) ||
                    containsEmoji(urlReport) ||
                    (isValidUrl(urlReport) && containsEmoji(urlReport) && !urlReport)) && (
                    <p className={style['error-url']}>※有効なURLを入力してください。</p>
                  )}
                  <div className={[style['url-note'], style['ml']].join(' ')}>
                    投稿した記事のURLを貼り付けてください。
                  </div>
                </div>
                <div>
                  <input
                    id="urlNo"
                    value={1}
                    type="radio"
                    checked={radioSelect == 1}
                    onChange={(e: any) => setRadioSelect(e.target.value)}
                  />
                  <label htmlFor="urlNo" className={[style['video__radio__label'], style['report-select']].join(' ')}>
                    画像で報告（最大１枚）
                  </label>
                  <div className={[style['url-note'], style['ml']].join(' ')}>
                    ストーリーズなど、時間で投稿が見えなくなってしまう場合は、スクリーンショットなどを撮り1枚ずつ投稿の報告をしましょう。
                  </div>
                  <div className={style['image-area']}>
                    {selectedImage && (
                      <div
                        style={{
                          marginLeft: '16px',
                        }}
                        className={[style['image-item'], style['report']].join(' ')}
                      >
                        <input
                          type="file"
                          id="imgupload"
                          accept=".png, .jpg, .jpeg"
                          style={{ display: 'none' }}
                          onChange={(e) => {
                            handleChangeFile(e);
                          }}
                        />
                        <label htmlFor="imgupload" className={style['reselect-image']}>
                          <img src={previewImg} style={{cursor: 'pointer'}} />
                        </label>
                      </div>
                    )}

                    {!selectedImage && (
                      <div
                        className={[style['upload'], style['report']].join(' ')}
                        style={{
                          marginLeft: '16px',
                          marginTop: '10px',
                          display: radioSelect == 2 ? 'none' : 'flex',
                        }}
                      >
                        <input
                          type="file"
                          id="imgupload"
                          accept=".png, .jpg, .jpeg"
                          style={{ display: 'none' }}
                          onChange={(e) =>handleChangeFile(e)}
                        />
                        <label htmlFor="imgupload" className={style['icon-select_file']}>
                          <img src="/images/client/camera.png" />
                        </label>
                      </div>
                    )}
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div className={style['btn']} style={{ backgroundColor: '#f7f7fb' }}>
            <div
              className={[style['btn-add'], checkDisabled() ? style['disabled'] : ''].join(' ')}
              onClick={() => {
                setOpenModalConfirm(true)
              }}
            >
              報告
            </div>
          </div>
        </div>
        <div className="footer-gray message-footer">© BIJIN&Co.</div>
      </div>
      {openModalConfirm && (
        <ModalConfirm
          onClose={() => setOpenModalConfirm(false)}
          onClick={handleRegisterReport}
          text={'この投稿を報告しますか？'}
        />
      )}
      {openModalFinish && (
        <ModalFinish
          onClose={() => setOpenModalFinish(false)}
          onClick={() => {
            changePage(
              detailData.detailJob.jobType === 0
                ? `/cast/post/${jobType}/${detailData.detailJob.messages?.obj.subscriberId}`
                : `/cast/post/${jobType}/${detailData.detailJob.messages?.obj.offerId}`
            )
          }}
          text={'報告が完了いたしました。ありがとうございました'}
        />
      )}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default ReportPage
