import { useEffect, useRef, useState } from 'react'
import nl2br from 'react-nl2br'
import { formatDate } from 'utils/formats'
import Slide from '~/common/Slide'
import PostConfirm from '../Modal/PostConfirm'
import style from './cast-draft.module.css'

const CastDraft = ({ listDetailDraft, profileCode }: any) => {
  const [showDetails, setShowDetails] = useState<number[]>([])
  const [isShowModalReply, setIsShowModalReply] = useState<number[]>([])
  const [detailItem, setDetailItem] = useState<any>()
  const [showDetailNote, setShowDetailNote] = useState<number[]>([])
  const [showDetailCaption, setShowDetailCaption] = useState<number[]>([])
  const [statusReply, setStatusReply] = useState(3)
  const [currentTime, setCurrentTime] = useState(0)
  const videoRef = useRef<HTMLVideoElement>(null)

  const handleShowDetail = (_id: number) => {
    const _showDetails = [...showDetails]
    const check = _showDetails.some((id: number, index: number) => {
      if (_id == id) {
        _showDetails.splice(index, 1)
        return true
      }
      return false
    })
    if (!check) {
      _showDetails.push(_id)
    }
    setShowDetails(_showDetails)
  }

  const handleShowDetailNote = (_id: number) => {
    const _showDetailNote = [...showDetailNote]
    const check = _showDetailNote.some((id: number, index: number) => {
      if (_id == id) {
        _showDetailNote.splice(index, 1)
        return true
      }
      return false
    })
    if (!check) {
      _showDetailNote.push(_id)
    }
    setShowDetailNote(_showDetailNote)
  }

  const handleShowDetailCaption = (_id: number) => {
    const _showDetailCaption = [...showDetailCaption]
    const check = _showDetailCaption.some((id: number, index: number) => {
      if (_id == id) {
        _showDetailCaption.splice(index, 1)
        return true
      }
      return false
    })
    if (!check) {
      _showDetailCaption.push(_id)
    }
    setShowDetailCaption(_showDetailCaption)
  }

  const handleShowModal = (_id: number) => {
    const _isShowModalReply = [...isShowModalReply]
    const check = _isShowModalReply.some((id: number, index: number) => {
      if (_id == id) {
        _isShowModalReply.splice(index, 1)
        return true
      }
      return false
    })
    if (!check) {
      _isShowModalReply.push(_id)
    }
    setIsShowModalReply(_isShowModalReply)
  }

  const checkMihaAndRakuten = () => {
    const pathName = location.origin
    if (pathName.includes('miha.') || pathName.includes('rakuten') || pathName.includes('miha-travel.')) return true
    return false
  }

  useEffect(() => {
    if (listDetailDraft?.length != 0) {
      const results: number[] = []
      listDetailDraft?.forEach((item: any) => {
        if (item.status == 1) {
          results.push(item.snsPostDraftId)
        }
      })
      setShowDetails(results)
    }
  }, [listDetailDraft])

  useEffect(() => {
    if (listDetailDraft?.length != 0) {
      const results: number[] = []
      listDetailDraft?.forEach((item: any) => {
        if (item?.caption?.length > 270 || item?.note?.length > 270) {
          results.push(item.snsPostDraftId)
        }
      })
      setShowDetailCaption(results)
      setShowDetailNote(results)
    }
  }, [listDetailDraft])

  return (
    <>
      {listDetailDraft?.length == 0 ? (
        <div className={style['container-no-data']}>
          <div className={style['no-data_text']}>投稿物の下書きはまだありません</div>
        </div>
      ) : (
        listDetailDraft?.map((item: any, index: number) => {
          return (
            <div key={index} className={style['container']}>
              <div className={style['header-draft']}>
                <div className={style['title-draft']}>{item?.name}</div>
                <div className={style['area-right']}>
                  {item?.status == 1 ? (
                    <div className={[style['status-draft'], style['no-reply']].join(' ')}>未回答</div>
                  ) : (
                    <div className={[style['status-draft'], style['replied']].join(' ')}>回答済</div>
                  )}
                  <div className={style['btnshow-detail_draft']} onClick={() => handleShowDetail(item.snsPostDraftId)}>
                    {showDetails.includes(item.snsPostDraftId) ? (
                      <img src="/images/client/lv-1-arrow-arrow-up.png" />
                    ) : (
                      <img className={style['disable-detail']} src="/images/client/lv-1-arrow-arrow-up.png" />
                    )}
                  </div>
                </div>
              </div>
              {showDetails.includes(item.snsPostDraftId) && (
                <div className={style['body']}>
                  {checkMihaAndRakuten() ? (
                    <div className={style['reply-draft']}>
                      <div className={style['reply-title']}>クライアント回答</div>
                      <div className={style['btn-area-miha']}>
                        <p>
                          ※クライアントからの回答は事務局より行います。
                          <br />
                          申請内容に修正点や疑問点があった場合、メッセージでキャストに連絡してください。
                        </p>
                      </div>
                      <div className={style['reply-note']}>
                        申請内容に不備があった場合、再度キャストに投稿の下書きを申請していただくメッセージをしてください。
                      </div>
                    </div>
                  ) : (
                    <div className={style['reply-draft']}>
                      <div className={style['reply-title']}>
                        クライアント回答
                        {item?.status == 2 && <span className={style['reply_status']}>修正なし（確認完了）</span>}
                        {item?.status == 3 && <span className={style['reply_status']}>修正依頼（再提出）</span>}
                        {item?.status == 4 && <span className={style['reply_status']}>修正依頼（再提出不要）</span>}
                      </div>
                      {item?.status == 1 ? (
                       <div className={style['btn-area']}>
                       <div
                         className={style['reply-status']}
                         onClick={() => {
                           setDetailItem(item)
                           handleShowModal(item?.snsPostDraftId)
                           setStatusReply(3)
                         }}
                       >
                         <p>修正依頼</p>
                         <p>（再提出）</p>
                       </div>
                       <div
                         className={style['reply-status']}
                         onClick={() => {
                           setDetailItem(item)
                           handleShowModal(item?.snsPostDraftId)
                           setStatusReply(4)
                         }}
                       >
                         <p>修正依頼</p>
                         <p>（再提出不要）</p>
                       </div>
                       <div
                         className={style['reply-status']}
                         onClick={() => {
                           setDetailItem(item)
                           handleShowModal(item?.snsPostDraftId)
                           setStatusReply(2)
                         }}
                       >
                         <p>修正なし</p>
                         <p>（確認完了）</p>
                       </div>
                        </div>
                      ) : (
                        <div className={style['reply-area_content']}>
                          {(item?.status == 4 || item?.status == 3) && (
                            <div className={style['content-edit']}>{nl2br(item?.contentEditRequest)}</div>
                          )}
                          {item?.status == 3 && <div className={style['edit-time']}>提出期間</div>}
                          {(item?.status == 4 || item?.status == 2) && (
                            <div className={style['edit-time']}>投稿期間</div>
                          )}
                          {(item?.requestStartTime || item?.requestEndTime) && (
                            <div className={style['time']}>
                              {formatDate(item?.requestStartTime)}　〜　{formatDate(item?.requestEndTime)}
                            </div>
                          )}
                        </div>
                      )}
                      <div className={style['reply-note']}>
                        申請内容に不備があった場合、再度キャストに投稿の下書きを申請していただくメッセージをしてください。
                      </div>
                    </div>
                  )}
                  <div className={style['draft-content']}>
                    <div className={style['draft-content_title']}>投稿画像</div>
                    <div className={style['draft-image']}>
                      <Slide images={item?.imageList} snsPostDraftId={item?.snsPostDraftId} />
                    </div>
                  </div>
                  <div className={style['draft-content']}>
                    <div className={style['draft-content_title']}>投稿動画</div>
                    <div style={{ textAlign: 'center' }}>
                      {item?.videoType ? (
                        <video ref={videoRef} key={currentTime} onEnded={() => setCurrentTime(Date.now())} className={style['video']} controls muted webkit-playsinline="webkit-playsinline" playsInline preload="auto" loop>
                          <source src={`${item?.videoUrl}`} type="video/mp4" />
                          <source src={`${item?.videoUrl}`} type="video/quicktime" />
                        </video>
                      ) : (
                        <div className={style['video-url']}>
                          <a href={item?.videoUrl} target="_blank">
                            {item?.videoUrl}
                          </a>
                        </div>
                      )}
                    </div>
                    {item?.videoType && (
                      <div className={style['download-video']}>
                        動画が見られない場合は{' '}
                        <a href={item?.videoUrl} download="video">
                          こちらからダウンロード
                        </a>{' '}
                        してご確認ください
                      </div>
                    )}
                  </div>
                  <div className={style['draft-content']}>
                    <div className={style['draft-content_title']}>投稿テキスト</div>
                    <p
                      className={[
                        style['draft-content_text'],
                        showDetailCaption.includes(item.snsPostDraftId) ? style['see-more-detail'] : '',
                      ].join(' ')}
                    >
                      {nl2br(item?.caption)}
                    </p>
                    <div style={{ textAlign: 'right' }}>
                      {showDetailCaption.includes(item.snsPostDraftId) && item?.caption?.length > 270 && (
                        <a className={style['see-more']} onClick={() => handleShowDetailCaption(item.snsPostDraftId)}>
                          続きを見る
                        </a>
                      )}
                    </div>
                    <div style={{ textAlign: 'right' }}>
                      {!showDetailCaption.includes(item.snsPostDraftId) && item?.caption?.length > 270 && (
                        <a className={style['see-more']} onClick={() => handleShowDetailCaption(item.snsPostDraftId)}>
                          閉じる
                        </a>
                      )}
                    </div>
                  </div>
                  <div className={style['draft-content']}>
                    <div className={style['draft-content_title']}>備考</div>
                    <p
                      className={[
                        style['draft-content_text'],
                        showDetailNote.includes(item.snsPostDraftId) ? style['see-more-detail'] : '',
                      ].join(' ')}
                    >
                      {nl2br(item?.note)}
                    </p>
                    <div style={{ textAlign: 'right' }}>
                      {showDetailNote.includes(item.snsPostDraftId) && item?.note?.length > 270 && (
                        <a className={style['see-more']} onClick={() => handleShowDetailNote(item.snsPostDraftId)}>
                          続きを見る
                        </a>
                      )}
                    </div>
                    <div style={{ textAlign: 'right' }}>
                      {!showDetailNote.includes(item.snsPostDraftId) && item?.note?.length > 270 && (
                        <a className={style['see-more']} onClick={() => handleShowDetailNote(item.snsPostDraftId)}>
                          閉じる
                        </a>
                      )}
                    </div>
                  </div>
                </div>
              )}
            </div>
          )
        })
      )}
      {isShowModalReply.includes(detailItem?.snsPostDraftId) && (
        <PostConfirm
          profileCode={profileCode}
          statusReply={statusReply}
          detailPost={detailItem}
          onClose={() => handleShowModal(detailItem?.snsPostDraftId)}
        />
      )}
    </>
  )
}

export default CastDraft
