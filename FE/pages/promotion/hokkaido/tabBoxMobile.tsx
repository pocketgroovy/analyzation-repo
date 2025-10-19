import style from './mobileStyle.module.css'
import Tab1 from './tab_1'
import Tab2 from './tab_2'
import Tab3 from './tab_3'
import { Swiper, SwiperSlide } from 'swiper/react'
import 'swiper/css'
import { useRef, useState } from 'react'

const TabBoxMobile = ({ size }: any) => {
  const swiperRef = useRef<any>(null)
  const [currentTab, setCurrentTab] = useState(0)

  const handleClick = (index: any) => {
    if (swiperRef.current && swiperRef?.current.swiper) {
      swiperRef.current.swiper.slideTo(index)
      setCurrentTab(index)
    }
  }

  return (
    <>
      <Swiper
        ref={swiperRef}
        className={`mySwiper ${style['tab-box']}`}
        onSlideChange={(index: any) => setCurrentTab(index.activeIndex)}
      >
        <SwiperSlide>
          <Tab1 size={size} />
        </SwiperSlide>
        <SwiperSlide>
          <Tab2 size={size} />
        </SwiperSlide>
        <SwiperSlide>
          <Tab3 size={size} />
        </SwiperSlide>
      </Swiper>
      <div className={style['bottom-tab']}>
        <div
          onClick={() => handleClick(0)}
          className={`${style['button-1']} ${style['button']} ${currentTab == 0 ? style['selected-button'] : ''}`}
        ></div>
        <div
          onClick={() => handleClick(1)}
          className={`${style['button-2']} ${style['button']} ${currentTab == 1 ? style['selected-button'] : ''}`}
        ></div>
        <div
          onClick={() => handleClick(2)}
          className={`${style['button-3']} ${style['button']} ${currentTab == 2 ? style['selected-button'] : ''}`}
        ></div>
      </div>
    </>
  )
}

export default TabBoxMobile
