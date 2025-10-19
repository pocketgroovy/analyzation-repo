import React, { memo, useEffect, useState } from 'react'

import styles from './Paginate.module.css'

const calcPage = (currentPage: number, totalPage: number) => {
  let activeArr = [
    currentPage - 2 > 0 ? currentPage - 2 : '',
    currentPage - 1 > 0 ? currentPage - 1 : '',
    currentPage,
    currentPage + 1 <= totalPage ? currentPage + 1 : '',
    currentPage + 2 <= totalPage ? currentPage + 2 : '',
  ]

  if ([1, 2, 3].some((i: any) => i === currentPage)) {
    activeArr = [1, totalPage >= 2 ? 2 : '', totalPage >= 3 ? 3 : '', totalPage >= 4 ? 4 : '', totalPage > 5 ? 5 : '']
  }

  const arrActiveWhenTheLast = [
    // totalPage - 4 > 0 ? totalPage - 4 : '',
    // totalPage - 3 > 0 ? totalPage - 3 : '',
    totalPage - 2 > 0 ? totalPage - 2 : '',
    totalPage - 1 > 0 ? totalPage - 1 : '',
    totalPage,
  ]

  if (arrActiveWhenTheLast.some((i: any) => currentPage === i)) {
    activeArr = [
      totalPage - 4 > 0 ? totalPage - 4 : '',
      totalPage - 3 > 0 ? totalPage - 3 : '',
      totalPage - 2 > 0 ? totalPage - 2 : '',
      totalPage - 1 > 0 ? totalPage - 1 : '',
      totalPage,
    ]
  }

  return activeArr.filter((v: any) => v)
}

const Paginate = ({ currentPage, onChangePage, totalPage, hide, customCurrentClass  }: any) => {
  const [active, setActive] = useState<any>(calcPage(currentPage, totalPage))

  const handlePrevClick = () => {
    if (currentPage !== 1) {
      const targetPage = currentPage - 1
      onChangePage(targetPage)
      setActive(calcPage(currentPage, totalPage))
    }
  }

  const handleNextClick = () => {
    const targetPage = currentPage + 1
    if (targetPage <= totalPage && targetPage !== totalPage) {
      onChangePage(targetPage)
      setActive(calcPage(currentPage, totalPage))
    }
  }

  const checkBtnPrev = () => {
    return currentPage === 1
  }
  const checkBtnNext = () => {
    return currentPage === totalPage
  }

  useEffect(() => {
    setActive(calcPage(currentPage, totalPage))
  }, [currentPage, totalPage])

  if (totalPage < 1 || hide || !totalPage) {
    return null
  }
  return (
    <div className={styles.wrap}>
      <div className={styles.paginateList}>
        <div
          className={[styles.paginateItem, checkBtnPrev() ? styles.disable : ''].join(' ')}
          onClick={() => currentPage !== 1 && onChangePage(1)}
        >
          «
        </div>
        <div
          className={[styles.paginateItem, checkBtnPrev() ? styles.disable : ''].join(' ')}
          onClick={handlePrevClick}
        >
          ‹
        </div>
        {active.map((i: any, index: number) => {
          return (
            <div
              key={index}
              onClick={() => i !== currentPage && onChangePage(i)}
              className={`${styles["paginateItem"]} ${currentPage === i ? styles["current"]: ''} ${(currentPage === i && customCurrentClass) ? styles["custom_current"]: ''}`}
            >
              {i}
            </div>
          )
        })}
        <div
          className={[styles.paginateItem, checkBtnNext() ? styles.disable : '']?.join(' ')}
          onClick={handleNextClick}
        >
          ›
        </div>
        <div
          className={[styles.paginateItem, checkBtnNext() ? styles.disable : '']?.join(' ')}
          onClick={() => currentPage !== totalPage && onChangePage(totalPage)}
        >
          »
        </div>
      </div>
    </div>
  )
}

export default memo(Paginate)
