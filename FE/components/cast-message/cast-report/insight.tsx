import { useRouter } from 'next/router'
import React, { useEffect, useState } from 'react'
import style from '../cast-post/edit/style.module.css'
import styles from './style.module.css'
import Lightbox from '~/ProfilePage/CoolLightbox'
import snsPostResource from 'services/snsPostResource'
import LoadingWave from '~/common/Loading/LoadingWave'
import ModalConfirm from '~/common/ModalConfirm'

const InsightReport = ({ jobType, detailData, detailReport }: any) => {
  const router = useRouter()
  const [files, setFiles] = useState<any[]>([])
  const [previewReport, setPreviewReport] = useState(false)
  const [previewInsight, setPreviewInsight] = useState(false)
  const [imageSelect, setImageSelect] = useState(-1)
  const [showLoading, setShowLoading] = useState(false)
  const [openModal, setOpenModal] = useState(false)
  const [arrIsUpdate, setArrIsUpdate] = useState<any[]>([])
  const [openModalConfirm, setOpenModalConfirm] = useState(false)

  const handleChangeFile = (e: any) => {
    const _file = e.target.files?.[0]
    const _images = [...files]
    const _arrIsUpdate = [...arrIsUpdate]
    if (_file.size > 5*1024*1024) {
      alert('選択したファイルは画像ファイルではありません、またはサイズは5MB以上です。')
    } else if (!['image/png', 'image/jpg', 'image/jpeg'].includes(e.target.files?.[0].type)) {
      alert('選択したファイルは画像ファイルではありません。')
    } else if (['image/png', 'image/jpg', 'image/jpeg'].includes(e.target.files?.[0].type)) {
      const url = URL.createObjectURL(_file)
      _images.push({ file: _file, src: url, alt: '' })
      _arrIsUpdate.push(_file.type.split('/')[1])
    }
    setArrIsUpdate([..._arrIsUpdate])
    setFiles([..._images])
    e.target.value = ''
  }

  const handleSelect = (index: number) => {
    setImageSelect(index)
  }

  const changePage = (url: string) => {
    router.push(url)
  }

  const handleRegisterInsight = async () => {
    
    setShowLoading(true)
    const formData = new FormData()
    formData.append('reportId', detailReport?.snsPostReportId)
    formData.append('jobId', detailReport?.jobId)
    formData.append('modelId', detailReport?.modelId)
    files.map((item: any) => {
      formData.append('imageInsightList', item.file)
    })
    
    if(arrIsUpdate.length < 5){
      for(let i = 0 ; i < 5 - arrIsUpdate.length ; i++){
        arrIsUpdate.push("jpg");
      }
    }

    formData.append('isUpdate', arrIsUpdate.toString())

    const result = await snsPostResource.registerInsight(formData)
    setShowLoading(false)
    if (result?.status == 200) {
      changePage(
        detailData.detailJob.jobType === 0
          ? `/cast/post/report/${jobType}/detail/${detailData.detailJob.messages?.obj.subscriberId}/${detailReport?.snsPostReportId}`
          : `/cast/post/report/${jobType}/detail/${detailData.detailJob.messages?.obj.offerId}/${detailReport?.snsPostReportId}`
      )
    }
  }

  // const getImage = async (url: string) => {
  //   return await fetch(url).then((r) => r.blob())
  // }

  // const convertImage = async () => {
  //   const _images = [...files]
  //   const _arrIsUpdate = [...arrIsUpdate]

  //   for (let i = 0; i < detailReport?.imageInsightList.length; i++) {
  //     const file = await getImage(
  //       `/uploaded/postinsignt/${detailReport?.snsPostInsightId}/${detailReport?.imageInsightList[i]}`
  //     )
  //     _images.push({
  //       file: file,
  //       src: `/uploaded/postinsignt/${detailReport?.snsPostInsightId}/${detailReport?.imageInsightList[i]}`,
  //       alt: '',
  //     })
  //     _arrIsUpdate.push(detailReport?.imageInsightList[i].split('.')[1])
  //   }
  //   setFiles(_images)
  //   setArrIsUpdate([..._arrIsUpdate])
  // }

  const handleConfirmDelete = () => {
    setOpenModal(true)
  }

  const handleDelete = async () => {
    files.splice(imageSelect, 1)
    setOpenModal(false)
    setImageSelect(-1)
  }

  // useEffect(() => {
  //   if (detailReport?.imageInsightList.length != 0) {
  //     convertImage()
  //   }
  // }, [detailReport?.imageInsightList])

  return (
    <>
      <div style={{ width: '100%', backgroundColor: '#f7f7fb' }} className={style['sp']}>
        <div className={style['header']}>
          <div className={[style['header-content'], style['insight-setting']].join(' ')}>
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
              インサイト提出
            </div>
          </div>
          <div style={{ width: '50%' }}></div>
        </div>
        <div className={style['container']} style={{ width: '100%', padding: '30px 0' }}>
          <div className={style['body']} style={{ paddingBottom: '30px' }}>
            <div className={style['title']}>
              <p>インサイト提出</p>
            </div>
            <div style={{ padding: '23px 0 0 18px' }}>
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
                    alt=""
                  />
                </>
              )}
              <div className={styles['image-insight']}>
                インサイト画面のスクリーンショット <span>（最大５枚）</span>
              </div>
              <div className={[style['image-area'], style['area-sp']].join(' ')}>
                {files.map((item: any, index: number) => {
                  return (
                    <div key={index} className={style['image-item']}>
                      <img
                        src={item.src}
                        onClick={() => {
                          handleSelect(index)
                          setPreviewInsight(true)
                        }}
                      />
                    </div>
                  )
                })}
                {files.length < 5 && (
                  <div className={style['upload']}>
                    <input
                      type="file"
                      id="imgupload"
                      accept=".png, .jpg, .jpeg"
                      style={{ display: 'none' }}
                      onChange={handleChangeFile}
                    />
                    <label htmlFor="imgupload" className={style['icon-select_file']}>
                      <img src="/images/client/camera.png" />
                    </label>
                  </div>
                )}
              </div>
            </div>
          </div>
          <div className={style['btn']} style={{ backgroundColor: '#f7f7fb' }}>
            <div
              className={[style['btn-add'], files.length == 0 ? style['disabled'] : ''].join(' ')}
              onClick={() => {
                setOpenModalConfirm(true)
              }}
            >
              報告
            </div>
          </div>
          <div className={style['note']}>
            <a
              style={{ textDecoration: 'underline', color: '#e02020', fontFamily: 'HiraginoSans-W3' }}
              href="https://cast-guide.cloudcasting.jp/offer/insight/"
              target="_blank"
            >
              ※インサイトの見方がわからない場合はこちら
            </a>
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
          onDelete={handleConfirmDelete}
        />
      )}
      {openModalConfirm && (
        <ModalConfirm
          onClose={() => setOpenModalConfirm(false)}
          onClick={handleRegisterInsight}
          text={'このインサイトを提出しますか？'}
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
      {showLoading && <LoadingWave show={showLoading} />}
      {openModal && (
        <ModalConfirm
          text={'この画像を削除します。本当によろしいですか？'}
          onClose={() => setOpenModal(false)}
          onClick={handleDelete}
        />
      )}
    </>
  )
}

export default InsightReport
