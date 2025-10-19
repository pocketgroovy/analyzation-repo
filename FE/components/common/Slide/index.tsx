import React, {
  useEffect,
  useState
} from 'react'
import 'react-responsive-carousel/lib/styles/carousel.min.css' // requires a loader
import { Carousel } from 'react-responsive-carousel'

import styles from './style.module.css'
import style
  from "~/client/job/CastManager/cast-draft.module.css";

const Slide = ({ images, snsPostDraftId }: any) => {
  const [currentImage, setCurrentImage] = useState(images[0] ?? '')
  const [buttonMsg, setButtonMsg] = useState('画像アドレスをコピー');
  const [disableCopyBtn, setDisableCopyBtn] = useState(false);
  const indicators = (clickHandler: (e: React.MouseEvent | React.KeyboardEvent) => void, isSelected: boolean) => {
    return (
      <li className={styles.dotItem} onClick={clickHandler}>
        <img
          src=""
          className={`${[styles.dot, isSelected ? styles.active : ''].join(' ')} item-indicator${snsPostDraftId}`}
        />
      </li>
    )
  }

  const prevBtn = (clickHandler: (e: React.MouseEvent | React.KeyboardEvent) => void, hasNext: boolean) => {
    return (
      <button
        className={[styles.button, styles.prev].join(' ')}
        style={{ background: ' #f5f5f5 url(/images/client/lv-1-arrow-arrow-up.png) no-repeat center/16px auto' }}
        onClick={clickHandler}
      ></button>
    )
  }

  const nextBtn = (clickHandler: (e: React.MouseEvent | React.KeyboardEvent) => void, hasPrev: boolean) => {
    return (
      <button
        className={[styles.button, styles.next].join(' ')}
        style={{ background: '#f5f5f5 url("/images/client/lv-1-arrow-arrow-up.png") no-repeat center/16px auto' }}
        onClick={clickHandler}
      ></button>
    )
  }

  const properties = {
    infiniteLoop: true,
    showStatus: false,
    showThumbs: false,
    showArrows: false,
    renderIndicator: indicators,
    renderArrowNext: nextBtn,
    renderArrowPrev: prevBtn,
    swipeScrollTolerance: 5,
  }

  useEffect(() => {
    const listItem = document.querySelectorAll(`.item-indicator${snsPostDraftId}`)
    listItem.forEach((item: any, index: number) => {
      item.src = `/uploaded/snsdraft/${snsPostDraftId}/images/${images[index]}`
    })

    const listItemUl = document.querySelectorAll('.control-dots')
    listItemUl.forEach((item: any) => {
      item.style.width = '60%'
      item.style.left = '20%'
      item.style.flexWrap = 'wrap'
      item.style.gap = '1px'
      item.classList.add('sp')
    })

    const listItemSlide = document.querySelectorAll('.carousel-slider')
    listItemSlide.forEach((item: any) => {
      item.style.paddingBottom = '96px'
    })

  }, [snsPostDraftId, images.length])

  const copyImageUrl = () => {
    if (window) {
      navigator.clipboard.writeText(`${window.origin}/uploaded/snsdraft/${snsPostDraftId}/images/${currentImage}`);
    }
    setDisableCopyBtn(true);
    setButtonMsg('コピーしました');

    setTimeout(() => {
      setButtonMsg('画像アドレスをコピー');
      setDisableCopyBtn(false);
    }, 2000);
  }

  const changeImage = (index: any) => {
    setCurrentImage(images[index])
  }

  return (
      <>
        {images.length > 0 &&
          <div style={{position: 'relative'}}>
            <div className={style['copy-container']}>
              <button className={style['copy-image']} onClick={copyImageUrl} disabled={disableCopyBtn}>{buttonMsg}</button>
            </div>
          </div>
        }
        <div className={styles.wrapper}>
          <div className={styles.topSlide}>
            <div className={styles.slideList}>
              <Carousel {...properties} className={styles.carousel} onChange={changeImage}>
                {images?.map((slide: any, index: number) => (
                  <div key={index} className={images.length > 5 ? styles['slideArea'] : ''}>
                    <div
                      className={styles.slideItem}
                      style={{ background: `url(/uploaded/snsdraft/${snsPostDraftId}/images/${slide})` }}
                    ></div>
                  </div>
                ))}
              </Carousel>
            </div>
          </div>
        </div>
      </>
  )
}

export default Slide
