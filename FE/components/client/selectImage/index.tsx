/* eslint-disable @next/next/no-img-element */
import Image from 'next/image'
import styles from './selectImage.module.css'
import { CancelRequestBody } from '../../../pages/client/settlement/cancel'
export type TypeModel = {
  modelId: number
  profileCode: string
  name: string
  bmsImageHash1: string
  orderId: number
  addSettlementFlag: boolean
  cancelStatus: string | null
  active: boolean
}
const ImageSelect = ({
  handleChangeModels,
  cancel,
  data,
  isPreview,
}: {
  handleChangeModels: (value: string) => void
  cancel: CancelRequestBody
  data: TypeModel[]
  isPreview?: boolean
}) => {
  const handleSelectModel = (modelId: string, status: boolean) => {
    if (isPreview || status === false) return
    handleChangeModels(modelId)
  }
  return (
    <div className={styles.select_container}>
      {isPreview ? <></> : <div className={styles.select_title}>{cancel.profilesCode.length}名選択中</div>}
      <div className={styles.select__image}>
        {data.map((i, index) => {
          return (
            <div className={styles.imageCast} key={`${i.modelId}${index}`}>
              <div
                className={`${styles.image_custom} ${i.active === false ? styles.inactive : ''} ${
                  cancel.profilesCode.includes(i.profileCode) && !isPreview ? styles.selected : ''
                }`}
                onClick={() => handleSelectModel(i.profileCode, i.active)}
              >
                <picture>
                  <img
                    src={`${i.bmsImageHash1 ? `${window.location.origin}${i.bmsImageHash1}` : '/images/no-image.png'}`}
                    alt="imageModel"
                    style={{
                      objectFit: 'contain',
                      color: '"#eff2f2',
                      width: '80px',
                      height: '80px',
                      minHeight: '80px',
                    }}
                  />
                </picture>
                <div className={styles.overlay} />
                <div className={`${!i.active ? styles.overlay_inactive : ''}`} />
              </div>
              {i.name}
            </div>
          )
        })}
      </div>
    </div>
  )
}
export default ImageSelect
