import React, { useEffect, useState } from 'react'
import style from './style.module.css'
import { useRouter } from 'next/router'
import Lightbox from '~/ProfilePage/CoolLightbox'
import ModalConfirm from '~/common/ModalConfirm'
import snsPostResource from 'services/snsPostResource'
import LoadingWave from '~/common/Loading/LoadingWave'

const EditImage = ({ detailPostDraft }: any) => {
  const router = useRouter()
  const [files, setFiles] = useState<any[]>([])
  const [imageSelect, setImageSelect] = useState(-1)
  const [openModal, setOpenModal] = useState(false)
  const [arrIsUpdate, setArrIsUpdate] = useState<any[]>([])
  const [showLoading, setShowLoading] = useState(false)

  const handleSelect = (index: number) => {
    setImageSelect(index)
  }

  const handleConfirmDelete = () => {
    setOpenModal(true)
  }

  const handleDelete = async () => {
    files.splice(imageSelect, 1)
    setOpenModal(false)
    setImageSelect(-1)
  }

  const handleChangeFile = (e: any) => {
    const _file = e.target.files?.[0]
    if (['image/png', 'image/jpg', 'image/jpeg'].includes(_file.type) && _file.size < 5*1024*1024) {
      const url = URL?.createObjectURL(_file)
      setFiles(prevFiles => [...prevFiles, { file: _file, src: url, alt: '' }])
      setArrIsUpdate(prevArrIsUpdate => [...prevArrIsUpdate, _file.type.split('/')[1]])
    } else {
      alert('選択したファイルは画像ファイルではありません、またはサイズは5MB以上です。')
    }
    e.target.value = ''
  }

  const handleSubmitDraft = async () => {
    setShowLoading(true)
    const formData = new FormData()
    files.map((item: any) => {
      formData.append('images', item.file)
    })
    formData.append('id', new Blob([JSON.stringify(detailPostDraft?.snsPostDraftId)], { type: 'application/json' }))
    formData.append('isUpdate', new Blob([JSON.stringify(arrIsUpdate)], { type: 'application/json' }));

    const result = await snsPostResource.saveImageDraft(formData)
    setShowLoading(false)
    if (result?.status == 200) {
      router.back()
    }
  }

  const getImage = async (url: string) => {
    return await fetch(url).then((r) => r.blob())
  }

  const convertImage = async () => {
    const _images = [...files]
    const _arrIsUpdate = [...arrIsUpdate]

    for (let i = 0; i < detailPostDraft?.imageList.length; i++) {
      const file = await getImage(`/uploaded/snsdraft/${detailPostDraft?.snsPostDraftId}/images/${detailPostDraft?.imageList[i]}`)
      _images.push({ file: file, src: `/uploaded/snsdraft/${detailPostDraft?.snsPostDraftId}/images/${detailPostDraft?.imageList[i]}`, alt: '' })
      _arrIsUpdate.push(detailPostDraft?.imageList[i].split('.')[1])
    }
    setFiles(_images)
    setArrIsUpdate([..._arrIsUpdate])
  }

  useEffect(() => {
    if (detailPostDraft?.imageList.length != 0) {
      convertImage()
    }
  }, [detailPostDraft?.imageList])

  return (
    <>
      <div style={{ width: '100%', backgroundColor: '#f7f7fb' }}>
        <div className={style['header']}>
          <div className={[style['header-content'], style['image']].join(' ')}>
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
            <div className={style['btn-text-1']}>画像</div>
          </div>
          <div style={{ width: '50%' }} className={style['sp']}></div>
        </div>
        <div className={style['container']} style={{ width: '100%', padding: '30px 0' }}>
          <div className={style['body']}>
            <div className={style['title']}>
              <p>投稿画像を設定する</p>
            </div>
            <div className={style['image-area']}>
              {files?.map((item: any, index: number) => {
                return (
                  <div key={index} className={style['image-item']}>
                    <img src={item.src} onClick={() => handleSelect(index)} />
                  </div>
                )
              })}
              {files?.length < 10 && (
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
          <div className={style['btn']} style={{ backgroundColor: '#f7f7fb' }}>
            <div
              className={[
                style['btn-add'],
                files.length == 0 || detailPostDraft?.status != 0 ? style['disabled'] : '',
              ].join(' ')}
              onClick={handleSubmitDraft}
            >
              保存
            </div>
          </div>
          <div className={style['note']}>
            投稿順に１枚ずつアップロードしてください。
            <br />
            （5MB以内/.PNG.JPG形式/最大10枚）
          </div>
        </div>
        <div className="footer-gray message-footer">© BIJIN&Co.</div>
      </div>
      <Lightbox
        currentImageIndex={imageSelect}
        setCurrentIndex={setImageSelect}
        isOpen={imageSelect > -1}
        onClose={() => setImageSelect(-1)}
        images={files}
        onDelete={detailPostDraft?.status == 0 ? handleConfirmDelete : null}
      />
      {openModal && (
        <ModalConfirm
          text={'この画像を削除します。本当によろしいですか？'}
          onClose={() => setOpenModal(false)}
          onClick={handleDelete}
        />
      )}
      {showLoading && <LoadingWave show={showLoading} />}
    </>
  )
}

export default EditImage
