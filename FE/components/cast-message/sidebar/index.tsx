import { useRouter } from 'next/router'
import style from './style.module.css'
const SideBar = ({ messageDetailData, active, link, listPost }: any) => {
  const router = useRouter()
  const id = router?.query?.id

  const changePage = (url: string) => {
    router.push(url)
  }

  const checkShowMarkDot = () => {
    if (listPost) {
      return listPost?.some((item: any, index: number) => {
        return ((item?.status == 2 || item?.status == 3 || item?.status == 4) && !item?.view)
      })
    }
    return false
  }

  return (
    <div>
      <ul className={[style['side-bar_area'], style['pc']].join(' ')}>
        <li
          className={[style['side-bar_item'], active === 1 && style['active']].join(' ')}
          onClick={() => {
            changePage(`${messageDetailData.detailJob.jobDetailLink.obj}?isShow=true`)
          }}
        >
          オファー詳細
        </li>
        <li
          className={[style['side-bar_item'], active == 2 && style['active']].join(' ')}
          onClick={() =>
            changePage(
              messageDetailData.detailJob.jobType === 0
                ? `/cast/message/job/${messageDetailData.detailJob.messages?.obj.subscriberId}`
                : `/cast/message/offer/${messageDetailData.detailJob.messages?.obj.offerId}`
            )
          }
        >
          メッセージ
        </li>
        <li
          className={[style['side-bar_item'], style['disabled']].join(' ')}
          // onClick={() => handleChangeTab(3)}
        >
          やることリスト
        </li>
        <li
          style={{ position: 'relative' }}
          className={[style['side-bar_item'], active === 4 && style['active']].join(' ')}
          onClick={() =>
            changePage(
              `/cast/post/${link}/${
                messageDetailData.detailJob.jobType === 0
                  ? messageDetailData.detailJob.messages?.obj.subscriberId
                  : messageDetailData.detailJob.messages?.obj.offerId
              }`
            )
          }
        >
          レポート
          {checkShowMarkDot() && <span className={style['dot']}></span>}
        </li>
      </ul>
      <ul className={[style['side-bar'], style['sp']].join(' ')}>
        <li
          className={[style['sidebar_item'], active === 1 && style['active']].join(' ')}
          onClick={() => {
            changePage(`${messageDetailData.detailJob.jobDetailLink.obj}?isShow=true`)
          }}
        >
          {active === 1 ? (
            <img src="/images/client/lv-1-icon-step-experience.png" />
          ) : (
            <img src="/images/client/icon-step-experience.png" />
          )}
          <p>オファー詳細</p>
        </li>
        <li
          className={[style['sidebar_item'], active === 2 && style['active']].join(' ')}
          onClick={() =>
            changePage(
              messageDetailData.detailJob.jobType === 0
                ? `/cast/message/job/${messageDetailData.detailJob.messages?.obj.subscriberId}`
                : `/cast/message/offer/${messageDetailData.detailJob.messages?.obj.offerId}`
            )
          }
        >
          {active === 2 ? (
            <img src="/images/client/lv-1-icon-message-black.png" style={{ paddingBottom: '2px' }} />
          ) : (
            <img src="/images/client/lv-1-icon-message.png" style={{ paddingBottom: '2px', width: '10px' }} />
          )}
          <p>メッセージ</p>
        </li>
        <li
          className={[style['sidebar_item'], style['disabled']].join(' ')}
          // onClick={() => handleChangeTab(3)}
        >
          <img src="/images/client/lv-1-icon-chack-3.png" style={{ paddingBottom: '4px' }} />
          <p>やることリスト</p>
        </li>
        <li
          className={[style['sidebar_item'], active === 4 && style['active']].join(' ')}
          onClick={() =>
            changePage(
              `/cast/post/${link}/${
                messageDetailData.detailJob.jobType === 0
                  ? messageDetailData.detailJob.messages?.obj.subscriberId
                  : messageDetailData.detailJob.messages?.obj.offerId
              }`
            )
          }
        >
          {active === 4 ? <img src="/images/client/lv-1-icon-file.png" /> : <img src="/images/client/icon-file.png" />}
          <p>レポート</p>
          {checkShowMarkDot() && <span className={[style['dot'], style['dotsp']].join(' ')}></span>}
        </li>
      </ul>
    </div>
  )
}

export default SideBar
