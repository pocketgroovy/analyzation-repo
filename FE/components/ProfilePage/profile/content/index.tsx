import React, { useRef, useState, useEffect } from 'react'
import { formtSilderImageUrl } from '../../../../utils/formats'
import style from './content.module.css'
// import Modal from '../../Modal';
import { motion } from 'framer-motion'
import LocalStorage from '../../../../services/localstorage'
import Lightbox from '../../CoolLightbox/'
const MODAL_BENEFITS = 'MODAL_BENEFITS'
const MAX_VIEWABLE_RATE = 3
// import Image from 'next/image'

const Content = ({ data, showBenefits }: { data: any; showBenefits: any }) => {
  const [detailViewAll, setDetailViewAll] = useState<boolean>(false)
  const wrapperRef = useRef(null)

  const onHandleContact = () => {
    LocalStorage.setContactAppointmentCast(`${data?.model?.name} (${data?.model?.profileCode})`)
  }

  const offerClick = () => {
    if (data.isLogin) {
      setTimeout(() => {
        location.href = '/client/cast-offer?casts=' + data?.model?.profileCode
      }, 500)
    } else {
      setTimeout(() => {
        location.href = '/client/login-form'
      }, 500)
    }
  }

  const numberWithCommas = (money: any) => {
    return money?.toString()?.replace(/\B(?=(\d{3})+(?!\d))/g, ',')
  }

  const [isOpen, setOpen] = useState(false)
  const [currentImageIndex, setCurrentIndex] = useState(0)

  const renderImageSlider = () => {
    const sliderImage = data?.sliderImages || []
    if (!sliderImage) return
    const sliderImageArray = Object.values(sliderImage).reverse()

    let images: any = []
    // make new array of slider
    for (const [key, value] of Object.entries(sliderImageArray)) {
      if (value) {
        images.push({
          src: formtSilderImageUrl(String(value)),
          alt: `Image ${parseInt(key) + 1}`,
          caption: `Image ${parseInt(key) + 1}`,
        })
      }
    }

    return (
      <ul className={style['pubprof-upimg']}>
        {sliderImageArray?.map((item: any, index: any) => {
          // if (!item) return null;
          if (item) {
            return (
              <li key={index} className={style['pubprof-upimg__item'] + ' ' + style['usrimg_s']}>
                <a
                  onClick={() => {
                    setOpen(true)
                    setCurrentIndex(index)
                  }}
                  data-lightbox="pc"
                >
                  <img
                    className={style['mediabox-img']}
                    src={formtSilderImageUrl(item)}
                    data-img={formtSilderImageUrl(item)}
                  />
                </a>
                <Lightbox
                  currentImageIndex={currentImageIndex}
                  setCurrentIndex={setCurrentIndex}
                  isOpen={isOpen}
                  onClose={() => setOpen(false)}
                  images={images}
                />

                <span className={style['pubprof-upimg__zoom']}></span>
              </li>
            )
          }
        })}
      </ul>
    )
  }

  return (
    <div className={style['content']}>
      <div className={style['pubprof-headertab']}>
        <div className={style['pubprof-contact']}>
          <h2 className={style['pubprof-contact__name']}>
            <span>{data?.model?.name}</span>さんに関するお問い合わせ
          </h2>
          <div className={style['pubprof-contact__btn-area']}>
            <p className={style['pubprof-contact__btn']} onClick={onHandleContact}>
              <a href="/contact/">
                <span>メールでのお問い合わせはこちら</span>
              </a>
            </p>
            <p className={style['pubprof-contact__btn']}>
              {!data?.role && (!data.isAlliance || data.isAllianceCast) ? (
                <a onClick={() => showBenefits()}>
                  <span>このキャストにオファーする</span>
                </a>
              ) : (
                <></>
              )}

              {data?.role && (!data.isAlliance || data.isAllianceCast) ? (
                <a onClick={() => offerClick()}>
                  <span>このキャストにオファーする</span>
                </a>
              ) : (
                <></>
              )}
            </p>
          </div>
        </div>
        <ul className={style['pubprof-headertab__list']}>
          <li className={style['pubprof-headertab__list__item'] + ' ' + style['active']}>
            <a href="">
              <span>TOP</span>
            </a>
          </li>
          <li className={style['pubprof-headertab__list__item']}>
            <a href={`/profile/${data?.model?.profileCode}/skill`}>
              <span>SKILL</span>
            </a>
          </li>
          <li className={style['pubprof-headertab__list__item']}>
            <a href={`/profile/${data?.model?.profileCode}/photo`}>
              <span>PHOTO</span>
            </a>
          </li>
          {data?.role === false ? (
            <li className={style['pubprof-headertab__list__item'] + ' ' + style['lock']}>
              <a onClick={() => showBenefits()}>
                <span>LIMITED</span>
              </a>
            </li>
          ) : (
            <li className={style['pubprof-headertab__list__item']}>
              <a href={`/profile/${data?.model?.profileCode}/limited`}>
                <span>LIMITED</span>
              </a>
            </li>
          )}
        </ul>
      </div>
      <div className={style['area-pubprof-top']}>
        {/* list image */}
        {renderImageSlider()}
        {/* breadcumb */}
        <ul className={style['pubprof-breadcrumb']} id="topic_path">
          <li className={style['pubprof-breadcrumb__item']}>
            <a href="https://cloudcasting.jp/">
              トップページ（どんなタレント・キャスティングも、カンタン、スマートに発注）
            </a>
          </li>
          <li className={style['pubprof-breadcrumb__item']}>{data?.model?.name ? data?.model?.name : 'キャスト名'}</li>
        </ul>
        {/* tag */}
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
        <div className={style['pubprof-wrap']}>
          {/* profile detail */}
          <div className={style['pubprof-box']}>
            <h2 className={style['pubprof-box__h']}>
              {data?.model?.name ? data?.model?.name : 'xxx'}さんのプロフィール詳細（略歴）
            </h2>
            <div className={style['pubprof-bio']}>
              {data?.model?.catchCopy != null && <p className={style['pubprof-bio__h']}>{data?.model?.catchCopy}</p>}
              <div className={style['pubprof-bio__floatbox']}>
                {/* video  */}
                {data?.model?.youtubeUrl && data?.youtubeId && (
                  <div className={style['pubprof-bio__media']}>
                    <iframe
                      width="560"
                      height="315"
                      src={`https://www.youtube.com/embed/${data?.youtubeId}`}
                      frameBorder="0"
                      allow="accelerometer; autoplay; encrypted-media; gyroscope; picture-in-picture"
                      allowFullScreen
                    ></iframe>
                  </div>
                )}
                {/* myapeal */}
                <p
                  className={style['pubprof-bio__text']}
                  dangerouslySetInnerHTML={{ __html: data?.model?.myAppeal?.replaceAll('\n', '</br>') }}
                />
              </div>
            </div>
          </div>
          {/* rate */}
          {data?.offers?.length > 0 && (
            <div className={style['pubprof-box']}>
              <h2 className={style['pubprof-box__h']}>
                {data?.model?.name ? data?.model?.name : 'xxx'}さんの評価 / レビュー
              </h2>
              <ul className={style['pubprof-review']}>
                {data?.offers.slice(0, MAX_VIEWABLE_RATE).map((offer: any) => (
                  <li className={style['pubprof-review__item']} key={offer.id}>
                    <div className={style['pubprof-review__head']}>
                      <div className={style['pubprof-rate']}>
                        <p className={style['pubprof-rate__star'] + ' ' + style[`rate${offer.evaluation}0`]}>☆☆☆☆☆</p>
                        <p className={style['pubprof-rate__num']}>{`${offer.evaluation}.0`}</p>
                      </div>
                    </div>
                  </li>
                ))}
              </ul>
              <div className={style['pubprof-morelink']}>
                {data?.role === false ? (
                  <a onClick={() => showBenefits()}>もっと見る</a>
                ) : (
                  <a href={`/profile/${data?.model?.profileCode}/limited/`}>もっと見る</a>
                )}
              </div>
            </div>
          )}
          {/* skill */}
          {data?.skillSize > 0 && (
            <div className={style['pubprof-box']}>
              <h2 className={style['pubprof-box__h']}>
                {data?.model?.name ? `${data?.model?.name}さんのスキル` : 'xxxさんのスキル'}
              </h2>
              <ul className={style['pubprof-skill']}>
                {data?.skills?.map((skill: any) => (
                  <li key={skill.id} className={style['pubprof-skill__item']}>
                    <div className={style['pubprof-skill__label']}>
                      {data?.skillGenre?.map(
                        (genre: any) =>
                          genre.id === skill.skillGenreId && <span>{genre.name ? genre.name : 'SNS投稿'}</span>
                      )}
                    </div>
                    <p className={style['pubprof-skill__title']}>{skill.title}</p>
                    <div className={style['pubprof-skilltable']}>
                      <div className={style['pubprof-skilltable__row']}>
                        <p className={style['pubprof-skilltable__th']}>参考報酬</p>
                        {skill.referencePrice > 0 ? (
                          <p className={style['pubprof-skilltable__td']}>
                            {numberWithCommas(skill.referencePrice)}円～
                          </p>
                        ) : (
                          <p className={style['pubprof-skilltable__td']}>0</p>
                        )}
                      </div>
                      <div className={style['pubprof-skilltable__row']}>
                        <p className={style['pubprof-skilltable__th']}>内容</p>
                        <p className={style['pubprof-skilltable__td'] + ' ' + style['noborder']}>{skill.detail}</p>
                      </div>
                    </div>
                  </li>
                ))}
              </ul>
              <div className={style['pubprof-morelink']}>
                <a href={`/profile/${data?.model?.profileCode}/skill/`}>もっと見る</a>
              </div>
            </div>
          )}
          {/* performance */}
          {data?.model?.performance != '' && (
            <div className={style['pubprof-box']}>
              <h2 className={style['pubprof-box__h']}>{data?.model?.name ? data?.model?.name : 'xxx'}さんの出演実績</h2>
              <div className={detailViewAll ? style['pubprof-detail'] : style['pubprof-detail'] + ' ' + style['oms']}>
                <p
                  className={style['pubprof-detail__text']}
                  dangerouslySetInnerHTML={{ __html: data?.model?.performance?.replaceAll('\n', '</br>') }}
                />
              </div>
              <div
                className={
                  detailViewAll ? style['pubprof-detailmore'] + ' ' + style['opened'] : style['pubprof-detailmore']
                }
              >
                <a onClick={() => setDetailViewAll(!detailViewAll)}>{detailViewAll ? '閉じる' : 'すべて表示する'}</a>
              </div>
            </div>
          )}
        </div>
      </div>
      <div className={style['pubprof-contact']}>
        <h2 className={style['pubprof-contact__name']}>
          <span>{data?.model?.name}</span>さんに関するお問い合わせ
        </h2>
        <div className={style['pubprof-contact__btn-area']}>
          <p className={style['pubprof-contact__btn']} onClick={onHandleContact}>
            <a href="/contact/">
              <span>メールでのお問い合わせはこちら</span>
            </a>
          </p>
          <p className={style['pubprof-contact__btn']}>
            {!data?.role && (!data.isAlliance || data.isAllianceCast) ? (
              <a onClick={() => showBenefits()}>
                <span>このキャストにオファーする</span>
              </a>
            ) : (
              <></>
            )}

            {data?.role && (!data.isAlliance || data.isAllianceCast) ? (
              <a onClick={() => offerClick()}>
                <span>このキャストにオファーする</span>
              </a>
            ) : (
              <></>
            )}
          </p>
        </div>
      </div>
    </div>
  )
}

export default Content
