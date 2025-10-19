import style from './style/searchSort.module.css'
import { useState } from 'react'
import React from 'react'

const SearchSort = React.memo(({ handleChangeTab, activedTab }: any) => {
  const [activeSort, setActiveSort] = useState(activedTab)
  const ChangeTab = (tab: any) => {
    setActiveSort(tab)
    handleChangeTab(tab)
  }
  return (
    <>
      <ul className={`${style['cast-search-sort']} ${style['pc']}`}>
        <li className={style['cast-search-sort__list']}>
          <div
            onClick={() => ChangeTab('priority')}
            className={`${style['cast-search-sort__link']} ${style['priority']} ${
              activeSort == 'priority' ? style['active'] : ''
            }`}
          >
            <span>おすすめ順</span>
          </div>
        </li>
        <li className={style['cast-search-sort__list']}>
          <div
            onClick={() => ChangeTab('name')}
            className={`${style['cast-search-sort__link']} ${style['name']} ${
              activeSort == 'name' ? style['active'] : ''
            }`}
          >
            <span>あいうえお順</span>
          </div>
        </li>
        <li className={style['cast-search-sort__list']}>
          <div
            onClick={() => ChangeTab('instagram')}
            className={`${style['cast-search-sort__link']} ${style['instagram']} ${
              activeSort == 'instagram' ? style['active'] : ''
            }`}
          >
            <span>
              Instagram
              <br />
              フォロワー数順
            </span>
          </div>
        </li>
        <li className={style['cast-search-sort__list']}>
          <div
            onClick={() => ChangeTab('twitter')}
            className={`${style['cast-search-sort__link']} ${style['twitter']} ${
              activeSort == 'twitter' ? style['active'] : ''
            }`}
          >
            <span>
              Twitter
              <br />
              フォロワー数順
            </span>
          </div>
        </li>
        <li className={style['cast-search-sort__list']}>
          <div
            onClick={() => ChangeTab('tiktok')}
            className={`${style['cast-search-sort__link']} ${style['tiktok']} ${
              activeSort == 'tiktok' ? style['active'] : ''
            }`}
          >
            <span>
              TikTok
              <br />
              フォロワー数順
            </span>
          </div>
        </li>
        <li className={style['cast-search-sort__list']}>
          <div
            onClick={() => ChangeTab('youtube')}
            className={`${style['cast-search-sort__link']} ${style['youtube']} ${
              activeSort == 'youtube' ? style['active'] : ''
            }`}
          >
            <span>
              You Tube
              <br />
              フォロワー数順
            </span>
          </div>
        </li>
        <li className={style['cast-search-sort__list']}>
          <div
            onClick={() => ChangeTab('otherwebsite')}
            className={`${style['cast-search-sort__link']} ${style['otherwebsite']} ${
              activeSort == 'otherwebsite' ? style['active'] : ''
            }`}
          >
            <span>その他Webサイト</span>
          </div>
        </li>
      </ul>
    </>
  )
})

SearchSort.displayName = 'SearchSort'
export default SearchSort
