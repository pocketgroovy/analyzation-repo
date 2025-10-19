import React from 'react'

import styles from './message-top.module.css'
const MessageTop = ({ client }: any) => {
  if (!client) return null
  return (
    <div className="area-all" style={{ paddingTop: '1rem', paddingLeft: 0, paddingRight: 0 }}>
      <div className={styles.block}>
        <a
          href={`/cast/enterprise/message/${client?.enterpriseUserId}/${client?.castUserId}`}
          className={styles.link}
        >{`${client?.client?.name}からのメッセージ`}</a>
        <div className={styles.detail}>
          <a
            href={`/cast/enterprise/message/${client?.enterpriseUserId}/${client?.castUserId}`}
            className={[
              styles.detailBtn,
              client?.auth?.obj?.itemCount?.unreadMessagesFromProduct > 0 ? styles.unread : '',
            ].join(' ')}
          >
            メッセージを見る
          </a>
        </div>
      </div>
    </div>
  )
}

export default MessageTop
