import style from './style/searchBox.module.css'
import { useState, useEffect } from 'react'
import { defaultSearchBoxData } from '../../../../utils/jobConstant'
import React from 'react'

const SearchBox = React.memo(({ paramSearchBox, handleChangeSearchBox, handleClickSearchBox }: any) => {
  const [data, setData] = useState(paramSearchBox)
  const [genderList, setGenderList] = useState<string[]>(paramSearchBox?.genderList ?? [])

  const clickCheckBoxGender = (gender: string) => {
    if (genderList?.includes(gender)) {
      setGenderList(genderList?.filter((item) => item !== gender))
    } else {
      setGenderList([...genderList, gender])
    }
  }

  const onClear = () => {
    setData(defaultSearchBoxData)
    setGenderList([])
  }

  useEffect(() => {
    handleChangeSearchBox(data, genderList)
  }, [data, genderList])

  return (
    <>
      <div className={style['search-box']}>
        <p className={style['search-box__h']}>年齢</p>
        <div className={style['search-box__inner']}>
          <input
            type="text"
            className={style['search-box__input']}
            maxLength={3}
            value={data?.minAge != null ? data?.minAge : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, minAge: e.target.value }))}
          />
          <span className={style['search-box__span']}>歳　〜</span>
          <input
            type="text"
            className={style['search-box__input']}
            maxLength={3}
            value={data?.maxAge != null ? data?.maxAge : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, maxAge: e.target.value }))}
          />
          <span className={style['search-box__span']}>歳</span>
        </div>
        <p className={style['search-box__h']}>身長</p>
        <div className={style['search-box__inner']}>
          <input
            type="text"
            className={style['search-box__input']}
            maxLength={3}
            value={data?.minHeight != null ? data?.minHeight : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, minHeight: e.target.value }))}
          />
          <span className={style['search-box__span']}>cm　〜</span>
          <input
            type="text"
            className={style['search-box__input']}
            maxLength={3}
            value={data?.maxHeight != null ? data?.maxHeight : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, maxHeight: e.target.value }))}
          />
          <span className={style['search-box__span']}>cm</span>
        </div>
        <p className={style['search-box__h']}>性別</p>
        <div className={`${style['search-box__inner']} ${style['search-box__inner--bp0']}`}>
          <div style={{ display: 'inline-block' }}>
            <input
              type="checkbox"
              id="male"
              checked={genderList?.includes('male')}
              onChange={() => clickCheckBoxGender('male')}
            />
            <label htmlFor="male" className={style['search-refine__radiosq__item']} style={{ lineHeight: '31px' }}>
              男性
            </label>
          </div>
          <div style={{ display: 'inline-block' }}>
            <input
              type="checkbox"
              id="female"
              checked={genderList?.includes('female')}
              onChange={() => clickCheckBoxGender('female')}
            />
            <label htmlFor="female" className={style['search-refine__radiosq__item']} style={{ lineHeight: '31px' }}>
              女性
            </label>
          </div>
          <div style={{ display: 'inline-block' }}>
            <input
              type="checkbox"
              id="extra"
              checked={genderList?.includes('extra')}
              onChange={() => clickCheckBoxGender('extra')}
            />
            <label htmlFor="extra" className={style['search-refine__radiosq__item']} style={{ lineHeight: '31px' }}>
              その他
            </label>
          </div>
        </div>
        <p className={style['search-box__h']}>Instagramフォロワー数</p>
        <div className={style['search-box__inner']}>
          <input
            type="text"
            className={style['search-box__input']}
            pattern="\d*"
            maxLength={9}
            value={data?.minInstagramFollower != null ? data?.minInstagramFollower : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, minInstagramFollower: e.target.value }))}
          />
          <span className={style['search-box__span']}>人　〜</span>
          <input
            type="text"
            className={style['search-box__input']}
            pattern="\d*"
            maxLength={9}
            value={data?.maxInstagramFollower != null ? data?.maxInstagramFollower : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, maxInstagramFollower: e.target.value }))}
          />
          <span className={style['search-box__span']}>人</span>
        </div>

        <p className={style['search-box__h']}>Twitterフォロワー数</p>
        <div className={style['search-box__inner']}>
          <input
            type="text"
            className={style['search-box__input']}
            pattern="\d*"
            maxLength={9}
            value={data?.minTwitterFollower != null ? data?.minTwitterFollower : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, minTwitterFollower: e.target.value }))}
          />
          <span className={style['search-box__span']}>人　〜</span>
          <input
            type="text"
            className={style['search-box__input']}
            pattern="\d*"
            maxLength={9}
            value={data?.maxTwitterFollower != null ? data?.maxTwitterFollower : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, maxTwitterFollower: e.target.value }))}
          />
          <span className={style['search-box__span']}>人</span>
        </div>
        <p className={style['search-box__h']}>TikTokフォロワー数</p>
        <div className={style['search-box__inner']}>
          <input
            type="text"
            className={style['search-box__input']}
            pattern="\d*"
            maxLength={9}
            value={data?.minTiktokFollower != null ? data?.minTiktokFollower : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, minTiktokFollower: e.target.value }))}
          />
          <span className={style['search-box__span']}>人　〜</span>
          <input
            type="text"
            className={style['search-box__input']}
            pattern="\d*"
            maxLength={9}
            value={data?.maxTiktokFollower != null ? data?.maxTiktokFollower : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, maxTiktokFollower: e.target.value }))}
          />
          <span className={style['search-box__span']}>人</span>
        </div>

        <p className={style['search-box__h']}>YouTubeチャンネル登録者数</p>
        <div className={style['search-box__inner']}>
          <input
            type="text"
            className={style['search-box__input']}
            pattern="\d*"
            maxLength={9}
            value={data?.minYoutubeFollower != null ? data?.minYoutubeFollower : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, minYoutubeFollower: e.target.value }))}
          />
          <span className={style['search-box__span']}>人　〜</span>
          <input
            type="text"
            className={style['search-box__input']}
            pattern="\d*"
            maxLength={9}
            value={data?.maxYoutubeFollower != null ? data?.maxYoutubeFollower : ''}
            onChange={(e) => setData((pre: any) => ({ ...pre, maxYoutubeFollower: e.target.value }))}
          />
          <span className={style['search-box__span']}>人</span>
        </div>
        <div className={style['search-box__btn']} style={{ cursor: 'pointer' }}>
          <div onClick={() => handleClickSearchBox()} className={style['search-box__btn_link']}>
            絞り込む
          </div>
        </div>
        <div style={{ width: '100%', height: '35px', display: 'flex', justifyContent: 'center' }}>
          <div
            onClick={() => onClear()}
            style={{
              fontSize: '12px',
              color: '#51b8b9',
              textDecoration: 'underline',
              cursor: 'pointer',
              textAlign: 'center',
              paddingBottom: '18px',
            }}
          >
            検索条件をクリア
          </div>
        </div>
      </div>
    </>
  )
})

SearchBox.displayName = 'SearchBox'
export default SearchBox
