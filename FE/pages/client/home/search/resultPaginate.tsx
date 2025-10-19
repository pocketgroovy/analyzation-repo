import Paginate from '../../../../components/common/Paginate/Paginate'
import style from './style/resultPaginate.module.css'
import paginateStyle from '../../../../components/common/Paginate/Paginate.module.css'

const ResultPaginate = ({
  currentPage,
  totalPage,
  onChangePage,
  numberOfElements,
  totalElements,
}: {
  currentPage: any
  totalPage: any
  onChangePage: (page: number) => void
  numberOfElements: any
  totalElements: any
}) => {
  return (
    <div className={style['paginate-box']}>
      <div className={style['paginate-result']}>
        <Paginate
          currentPage={currentPage}
          totalPage={totalPage}
          onChangePage={onChangePage}
          customCurrentClass={paginateStyle.custom_current}
        />
      </div>
      <p className={style['search-result__caption']}>{`${totalElements}件中 ${numberOfElements}件表示`}</p>
    </div>
  )
}

export default ResultPaginate
