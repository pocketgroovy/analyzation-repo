import { useState } from 'react'
import nl2br from 'react-nl2br'
import CastSkill from './CastSkill'
import 'react-image-lightbox/style.css'
import style from './style.module.css'
import CastPhoto from './CastPhoto'
import Lightbox from '../CoolLightbox'
const TabTop = ({ data, onChange, images }: any) => {
  const [showMore, setShowMore] = useState(false)
  const [imageSelect, setImageSelect] = useState(-1)
  const handleChangeTab = (value: number) => {
    onChange(value)
  }
  const handleSelect = (index: number) => {
    setImageSelect(index)
  }

  return (
    <>
      <div className={style['mypage-castprof-main']}>
        <div className={style['mypage-castprof-wrap']}>
          <ul className={style['mypage-castprof-upimg']}>
            {images.map((image: any, index: number) => {
              return <CastPhoto image={image} key={index} onSelect={() => handleSelect(index)} />
            })}
          </ul>

          <h2 className={style['mypage-castprof-lv2h']}>{data.modelOne.name}のプロフィール略歴</h2>
          <div className={style['mypage-castprofile']}>
            {data.modelOne.catchCopy != null && data.modelOne.catchCopy != '' && (
              <p className={style['mypage-castprofile__title']}>{data.modelOne.catchCopy}</p>
            )}
            <div className={style['mypage-castprofile__flex']}>
              {data.modelOne.myAppeal != null && data.modelOne.myAppeal != '' && (
                <div className={style['mypage-castprofile__text']}>{nl2br(data?.modelOne?.myAppeal)}</div>
              )}
              {data.youtubeUrl != null && data.youtubeUrl != '' && (
                <div className={style['pubprof-bio__media']}>
                  <iframe
                    width="320"
                    height="180"
                    src={`https://www.youtube.com/embed/${data.youtubeUrl}`}
                    frameBorder="0"
                    allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture"
                    allowFullScreen
                  ></iframe>
                </div>
              )}
            </div>
          </div>

          <h2 className={style['mypage-castprof-lv2h']}>{data.modelOne.name}のスキル</h2>
          <CastSkill data={data} />
          <p className={style['mypage-skillset-more']}>
            <button onClick={() => handleChangeTab(2)}>
              もっと見る
            </button>
          </p>

          {data.modelOne.performance && (
            <h2 className={style['mypage-castprof-lv2h']}>{data.modelOne.name}の出演実績</h2>
          )}
          {data.modelOne.performance && (
            <div className={style['mypage-castprof-exp2']}>
              <p className={`${style['mypage-castprof-exp2__text']} ${style[!showMore ? 'textclose' : '']}`}>
                {nl2br(data.modelOne.performance)}
              </p>
              {!showMore ? (
                <a className={style['mypage-castprof-exp2__more']} onClick={() => setShowMore(true)}>
                  すべて表示する
                </a>
              ) : (
                <a
                  className={`${style['mypage-castprof-exp2__more']} ${style['linkopen']}`}
                  onClick={() => setShowMore(false)}
                >
                  閉じる
                </a>
              )}
            </div>
          )}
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

export default TabTop
