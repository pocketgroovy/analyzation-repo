import style from './style/searchLink.module.css'
import React from 'react'

const SearchLink = React.memo(({ onSearchLink }: any) => {
  return (
    <>
      <div className={style['cast-search-link']}>
        <span className={style['cast-search-link__header']}>こだわり検索</span>
        <a className={style['cast-search-link__button']} onClick={() => onSearchLink()}>
          タレント・有名人から探す
        </a>
        <a className={style['cast-search-link__button']} href="/collaboration/productionform/productionlist">
          提携プロダクション一覧
        </a>
        <a className={style['cast-search-link__button']} href="/category">
          キャストジャンル一覧
        </a>
      </div>
      <div className={style['cast-search-link']}>
        <span className={style['cast-search-link__header']}>お気軽にお問合せください</span>
        <div className={style['margin-top-20']}>
          <a className={style['cast-search-refer-link__button']} href="/client/advertisement">
            CM・広告
          </a>
          <span> ｜</span>
          <a className={style['cast-search-refer-link__button']} href="/client/media">
            テレビ・ラジオ番組
          </a>
          <span> ｜</span>
          <a className={style['cast-search-refer-link__button']} href="/client/lecture">
            講演会・特別講師
          </a>
          <span> ｜</span>
          <a className={style['cast-search-refer-link__button']} href="/client/event">
            イベント・催事
          </a>
          <span> ｜</span>
          <a className={style['cast-search-refer-link__button']} href="/client/sns-marketing">
            SNSマーケティング
          </a>
          <span> ｜</span>
          <a className={style['cast-search-refer-link__button']} href="/client/youtuber">
            ユーチューバータイアップ
          </a>
          <span> ｜</span>
          <a className={style['cast-search-refer-link__button']} href="/client/audition">
            オーディション
          </a>
          <span> ｜</span>
          <a className={style['cast-search-refer-link__button']} href="/client/gather-people">
            {' '}
            集客・動員
          </a>
        </div>
      </div>
      <div className={`${style['cast-search-link']} ${style['padding-left-20']}`}>
        <a href="/simulator">
          <div className={style['simulator-image']}></div>
        </a>
        <br />
        <a href="/promotion/lecture/">
          <div className={style['lecture-image']}></div>
        </a>
        <br />
        <a target="_blank" rel="noreferrer" href="https://guide.cloudcasting.jp/document/">
          <div className={style['package-image']}></div>
        </a>
      </div>
    </>
  )
})

SearchLink.displayName = 'SearchLink'
export default SearchLink
