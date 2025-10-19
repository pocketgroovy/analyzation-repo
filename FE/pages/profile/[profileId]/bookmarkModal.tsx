import style from './style/style.module.css'

const BookmarkModal = ({ isLikeModel, onClickBookmarkModal }: any) => {
  return (
    <>
      <div className={style['modal']}>
        <div className={style['modal-content']}>
          <div className={style['modal-header']}>お気に入り登録</div>
          <div className={style['modal-body']}>
            {isLikeModel ? 'お気に入りリストに登録しました' : 'お気に入りリストから削除しました'}
          </div>
          <div className={style['modal-footer']}>
            <div className={style['button-ok']} onClick={onClickBookmarkModal}>
              はい
            </div>
          </div>
        </div>
      </div>
    </>
  )
}

export default BookmarkModal
