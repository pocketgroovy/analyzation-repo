import style from './style/searchList.module.css'
import CardResult from './cardResult'
import ResultPaginate from './resultPaginate'
import Image from 'next/image'
import React from 'react'

const SearchList = React.memo(({ currentPage, dataUser, castData, handleChangePage }: any) => {
  return (
    <>
      {castData?.totalElements > 0 && (
        <>
          {castData?.content?.map((cast: any, index: number) => (
            <div className={style['cast-search-list']} key={index}>
              <CardResult dataUser={dataUser} castData={cast} />
            </div>
          ))}
          <ResultPaginate
            totalElements={castData?.totalElements}
            currentPage={parseInt(currentPage) + 1}
            totalPage={castData?.totalPages}
            onChangePage={(page: number) => handleChangePage(page - 1)}
            numberOfElements={castData?.numberOfElements}
          />
          <div className={style['bottom-box']}></div>
        </>
      )}

      {castData?.totalElements == 0 && (
        <>
          <div className={style['lp-search-none']}>
            <div className={style['lp-search-none__icon']}>
              <Image src="/images/FE/client/search/icon_search_none.png" alt="" width={53} height={53} />
            </div>

            <p className={style['lp-search-none__catch']}>該当するキャストは０人です</p>
            <p className={style['lp-search-none__text']}>検索条件を指定し直して、再度検索をしてください。</p>
            <a href="/contact/" className={style['lp-search-none__back']} target="_blank">
              お探しのキャストが見つからない場合も、
              <br />
              お気軽にお問い合わせください。
            </a>
          </div>
        </>
      )}
    </>
  )
})
SearchList.displayName = 'SearchList'

export default SearchList
