import style from './style/searchBoxRight.module.css'
import React, { Fragment, useState } from 'react'

const SearchBoxRight = React.memo(
  ({ queryKeyword, totalElements, useSearchValue, onSearchParamChange, onClickSearchBoxRight }: any) => {
    const [keyword, setKeyword] = useState(queryKeyword)
    const handleInputChange = (keyword: any) => {
      setKeyword(keyword)
      onSearchParamChange(keyword.trim())
    }

    return (
      <>
        <div className={style['search-box']}>
          <div className={`${style['search-box__inner']} ${style['search-box__inner_1']}`}>
            <div className={style['search-box__free']}>
              <input
                value={keyword}
                onChange={(e) => handleInputChange(e.target.value)}
                type="text"
                className={`${style['search-box__input']} ${style['search-box__input--100']} ${style['width-780']}`}
                placeholder="フリーワード検索・キャスト名・プロフィールコード・SNSユーザー名など"
              />
              <button className={style['search-box__input__btn']} onClick={() => onClickSearchBoxRight()}></button>
            </div>
          </div>
        </div>
        <div className={style['cast-search-result']}>
          <div className={style['cast-search-result__flex']}>
            <p className={style['cast-search-result__h']}>キャスト検索</p>
            <p className={style['cast-search-result__number']}>
              <span className={style['cast-search-result__number__big']}>
                {totalElements}
                <span className={style['cast-search-result__number__green']}>人</span>
              </span>
              が該当しました
            </p>
          </div>
          <div>
            {useSearchValue?.length > 0 && (
              <div className={style['cast-search-result__footer']}>
                <p className={style['cast-search-result__footer__h']}>検索結果：</p>
                <p className={style['cast-search-result__footer__text']}>
                  {useSearchValue.map((value: any, index: number) => (
                    <Fragment key={index}>
                      <span>{value}</span>
                      {index != useSearchValue?.length - 1 && <span>、</span>}
                    </Fragment>
                  ))}
                </p>
              </div>
            )}
          </div>
        </div>
      </>
    )
  }
)

SearchBoxRight.displayName = 'SearchBoxRight'
export default SearchBoxRight
