import { formtSilderImageUrl } from 'utils/formats'
import style from './style/leftContent.module.css'
import { useEffect, useState } from 'react'
import Lightbox from '../../../components/ProfilePage/CoolLightbox'

export type SliderImages = {
  sliderImage1: string
  sliderImage2: string
  sliderImage3: string
  sliderImage4: string
}

export type smallImages = {
  bmsImageHash1: string
  image2: string
  image3: string
  image4: string
}

const LeftContent = ({ data, profileCode }: any) => {
  const [subImage, setSubImage] = useState<string[]>([])
  const [listMainImages, setListMainImages] = useState<string[]>([])
  const [isOpen, setOpen] = useState(false)
  const [currentImageIndex, setCurrentIndex] = useState(0)
  const [images, setImages] = useState<any[]>([])
  const [mainImage, setMainImage] = useState('/images/FE/cast/profile/noimage.png')

  const renderImageSlider = () => {
    let images: any = []
    const sliderImage: SliderImages = data?.sliderImages || []
    if (!sliderImage) return
    const sliderImageArray = Object.values(sliderImage).reverse()
    for (const [key, value] of Object.entries(sliderImageArray)) {
      if (value) {
        images.push({
          src: formtSilderImageUrl(String(value)),
          alt: `Image ${parseInt(key) + 1}`,
          caption: `Image ${parseInt(key) + 1}`,
        })
      }
    }
    setImages(images)
  }

  const renderMainImages = () => {
    const smallImages: smallImages = data?.sliderImages ?? {}
    const arraySmallImages: string[] = Object.values(smallImages)
    let arrayImages = arraySmallImages.reverse().map((image: string) => {
      if (image == null) return '/images/FE/cast/profile/noimage.png'
      return image
    })
    setListMainImages(arrayImages)
    setMainImage(arrayImages[0])
  }

  const renderSubImages = () => {
    const smallImages: smallImages = data?.imageSmall ?? {}
    let outputArray: string[] = []
    const arraySmallImages: string[] = Object.values(smallImages)
    let arrayImages = arraySmallImages.reverse().map((image: string) => {
      if (image == null) return '/images/FE/cast/profile/noimage.png'
      return image
    })
    if (arrayImages.length == 4) {
      outputArray.push(arrayImages[0])
      outputArray.push(arrayImages[1])
      outputArray.push(arrayImages[3])
      outputArray.push(arrayImages[2])
    }
    setSubImage(outputArray)
  }

  const checkErrorImage = (img: string) => {
    if (img.length > 0 && img[0] == '/') return false
    return true
  }

  useEffect(() => {
    renderImageSlider()
    renderMainImages()
    renderSubImages()
  }, [data])

  return (
    <>
      <div className={`${style['sp']} ${style['pubprof-sidebox__name-sp']}`}>
        <h1 className={style['pubprof-sidebox__name']}>{data?.model?.name}</h1>
        <p className={style['pubprof-sidebox__profile-code']}>プロフィールコード：{profileCode}</p>
        <ul className={style['pubprof-tags']}>
          {data?.model?.genretags.length > 0 &&
            data?.model?.genretags.map(
              (tag: any) =>
                tag.negativeFlag !== 1 &&
                tag.mainImg != null && (
                  <li key={tag.id} className={style['pubprof-tags__item']}>
                    <img src={`/uploaded/genre/${tag.id}/${tag.mainImg}`} alt="" />
                  </li>
                )
            )}
        </ul>
      </div>
      <div className={style['left-content']}>
        <div
          className={style['main-image']}
          style={{
            backgroundImage: checkErrorImage(mainImage) ? `url(/${mainImage}?d=700)` : `url(${mainImage}?d=700)`,
          }}
          onClick={() => {
            setOpen(true)
          }}
        >
          <div
            className={style['zoom-area']}
            onClick={() => {
              setOpen(true)
            }}
          >
            <div className={style['zoom-icon']}></div>
          </div>
        </div>

        <div className={style['list-image-container']}>
          <div className={style['list-image']}>
            {subImage.map((image: string, index: number) => (
              <>
                <div
                  className={`${style['sub-image']} ${
                    image != '/images/FE/cast/profile/noimage.png' ? style['image'] : ''
                  }`}
                  key={index}
                  style={{
                    backgroundImage: checkErrorImage(image) ? `url(/${image})` : `url(${image}?v=${new Date().getTime()})`,
                  }}
                  onClick={() => {
                    if (image != '/images/FE/cast/profile/noimage.png') {
                      setMainImage(listMainImages[index])
                      setCurrentIndex(index)
                    }
                  }}
                ></div>
                <Lightbox
                  currentImageIndex={currentImageIndex}
                  setCurrentIndex={setCurrentIndex}
                  isOpen={isOpen}
                  onClose={() => setOpen(false)}
                  images={images}
                />
              </>
            ))}
          </div>
        </div>
      </div>
    </>
  )
}

export default LeftContent
