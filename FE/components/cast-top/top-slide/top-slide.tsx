import { useRouter } from 'next/router'
import React from 'react'
import 'react-responsive-carousel/lib/styles/carousel.min.css' // requires a loader
import { Carousel } from 'react-responsive-carousel'

import styles from './top-slide.module.css'
import Button from '../../common/Button/Button'

const TopSlide = ({ slides = [''] }: any) => {
  const router = useRouter()

  const indicators = (clickHandler: (e: React.MouseEvent | React.KeyboardEvent) => void, isSelected: boolean) => (
    <li className={styles.dotItem} onClick={clickHandler}>
    </li>
  )

  const handleClickItem = (index: number) => {
    const currentElement = slides[index]
    if (currentElement) {
      router.push(`/cast/job/${currentElement?.jobToken}`)
    }
  }

  const properties = {
    autoPlay: false,
    infiniteLoop: false,
    showStatus: false,
    showThumbs: false,
    // showIndicators: false,
    showArrows: false,
    renderIndicator: indicators,
    onClickItem: handleClickItem,
    swipeScrollTolerance: 5,
  }

  return (
    <div className={styles.wrapper}>
      <div className={styles.topSlide}>
        <div className={styles.slideList}>
          <Carousel {...properties}>
            {slides?.map((slide: any, index: number) => (
              <div key={index}>
                <div
                  className={`${styles.blurContainer}`}
                  style={{ '--background-image': `url(/uploaded/job/${slide?.jobToken}/${slide?.mainImg})` }}
                >
                  <div className={styles.imageDiv}>
                    <img src={`/uploaded/job/${slide?.jobToken}/${slide?.mainImg}?d=690`} alt="Job Image" className={styles.clearImage} />
                  </div>
                </div>
                <div className={styles.slideCaption}>
                  <Button className={styles.buttonPickup}>PICK UP</Button>
                  <span className={styles.captionContent}>{slide?.jobName}</span>
                </div>
              </div>
            ))}
          </Carousel>
        </div>
        {/* <button
          className={[styles.button, styles.prev].join(' ')}
          style={{ background: 'url(/images/model/icon_slide_l.png) no-repeat center/16px auto' }}
          onClick={handlePrevClick}
        ></button>
        <button
          className={[styles.button, styles.next].join(' ')}
          style={{ background: 'url("/images/model/icon_slide_r.png") no-repeat center/16px auto' }}
          onClick={handleNextClick}
        ></button> */}
      </div>

      {/* <ul className={styles.dotList}>
        {Array(slideList?.length)
          .fill(1)
          .map((i: any, index: number) => (
            <li key={index} className={styles.dotItem}>
              <button
                className={[styles.dot, index === current ? styles.active : ''].join(' ')}
                onClick={() => setCurrent(index)}
              ></button>
            </li>
          ))}
      </ul> */}
    </div>
  )
}

export default TopSlide
