import style from '~/../pages/client/home/search/style/searchArea.module.css'
import React, { Fragment, useState } from 'react'

export type TLivingSearchProps = {
  prefectureValue?: [string, string][]
  countryValue?: [string, string][]
  area?: string
  checkedLivingCountry?: Set<string>
  checkedLivingPlace?: Set<string>
  setCheckedLivingPlace: (checkedLivingPlace: Set<string>) => void
  setCheckedLivingCountry: (checkedLivingCountry: Set<string>) => void
  checkLivingCountry: (livingCountry: string) => void
  checkLivingPlace: (livingPlace: string) => void
  onSearch: () => void
  getCountryValue: (key: string) => void
  getPrefectureValue: (key: string) => void
  textPlace?: string[]
}
const LivingSearch = React.memo(
  ({
    prefectureValue,
    countryValue,
    area,
    checkedLivingCountry,
    checkedLivingPlace,
    checkLivingCountry,
    checkLivingPlace,
    onSearch,
    getCountryValue,
    getPrefectureValue,
    textPlace,
  }: TLivingSearchProps) => {
    const [myArray, setMyArray] = useState<string[]>([
      '北海道',
      '福島県',
      '神奈川県',
      '愛知県',
      '和歌山県',
      '山口県',
      '高知県',
      '鹿児島県',
      '沖縄県',
    ])

    return (
      <>
        <div className={style['cast-search-area__inner']}>
          <p className={style['cast-search-area__search']}>
            <span>{area}エリア</span>からさがす
          </p>
          <div className={style['cast-search-area__search-result']}>
            <p className={style['cast-search-area__search-result__text']}>
              {textPlace != null &&
                textPlace?.length > 0 &&
                textPlace?.map((value: string, index: number) => (
                  <Fragment key={index}>
                    <span className={style['font-bold']}>{value}</span>
                    <span>　</span>
                  </Fragment>
                ))}
            </p>
            <div
              className={`${style['cast-search-area__fukidashi']} ${style['cast-search-area__fukidashi--resident']}`}
            >
              <p className={style['cast-search-area__fukidashi__h']}>{area}エリアからさがす</p>
              {area == '在住' && (
                <>
                  <p className={style['cast-search-area__fukidashi__title']}>居住地国</p>
                  <div className={`${style['cast-search-area__checkbox']} ${style['cast-search-area__checkbox_1']}`}>
                    {countryValue &&
                      countryValue.map(([key, value], index: number) => (
                        <div key={index}>
                          <input
                            type="checkbox"
                            id={key + area}
                            onChange={() => checkLivingCountry(key)}
                            checked={checkedLivingCountry?.has(key)}
                          />
                          <label htmlFor={key + area} className={style['search-refine__radiosq__item']}>
                            {value}
                          </label>
                        </div>
                      ))}
                  </div>
                </>
              )}
              <div className={!checkedLivingCountry?.has('JP') && area == '在住' ? `${style['disabled-li']}` : ''}>
                <p className={style['cast-search-area__fukidashi__title']}>{area}都道府県</p>
                <div className={style['cast-search-area__fukidashi__bottom']}>
                  {prefectureValue &&
                    prefectureValue.map(
                      ([key, value], index: number) =>
                        index != 0 && (
                          <Fragment key={index}>
                            <div
                              className={`${style['cast-search-area__checkbox']} ${style['cast-search-area__checkbox_2']}`}
                            >
                              <input
                                type="checkbox"
                                id={value + area}
                                onChange={() => checkLivingPlace(key)}
                                checked={checkedLivingPlace?.has(key)}
                              />
                              <label htmlFor={value + area} className={style['search-refine__radiosq__item']}>
                                {value}
                              </label>
                              <br />
                            </div>
                            {myArray.includes(value) && <br />}
                          </Fragment>
                        )
                    )}
                </div>
              </div>
              <div className={style['search-box__btn']} style={{ cursor: 'pointer' }}>
                <div className={style['search-box__btn_link']} onClick={() => onSearch()}>
                  絞り込む
                </div>
              </div>
            </div>
          </div>
        </div>
      </>
    )
  }
)

LivingSearch.displayName = 'LivingSearch'
export default LivingSearch
