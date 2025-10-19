import { useState } from 'react'
import CastPhoto from './CastPhoto'
import style from './style.module.css'
import Lightbox from '../CoolLightbox'
import Link from 'next/link'

const TabPhoto = ({ images }: any) => {
  const [imageSelect, setImageSelect] = useState(-1)
  const handleSelect = (index: number) => {
    setImageSelect(index)
  }
  return (
    <>
      <div className={style['mypage-castprof-main']}>
        <div className={style['mypage-castprof-wrap']}>
          <div className={style['mypage-castprof-btnflex']}>
            <h2 className={style['mypage-castprof-lv2h']}>PHOTO</h2>
            <p className={style['mypage-castprof-orange-btn']}>
              <Link href="/cast/profile/image">
                <button className={style['btn_orange']}>写真の編集</button>
              </Link>
            </p>
          </div>
          <ul className={style['mypage-castprof-photolist']}>
            {images.map((image: any, index: number) => {
              return <CastPhoto image={image} key={index} isSmallImg onSelect={() => handleSelect(index)} />
            })}
          </ul>
        </div>
      </div>
      <Lightbox
        currentImageIndex={imageSelect}
        setCurrentIndex={setImageSelect}
        isOpen={imageSelect > -1}
        onClose={() => setImageSelect(-1)}
        images={images}
      />
    </>
  )
}

export default TabPhoto
