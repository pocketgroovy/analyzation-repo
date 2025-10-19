import React, { useEffect, useRef } from 'react'
import ChatItem from '../chat-item/chat-item'
import ScrollToBottom from 'react-scroll-to-bottom'

import styles from './chat-box.module.css'

const ChatBox = ({ messages, onCallModalConfirm, showTaxText, hasTaxCode }: any) => {
  const ref = useRef<any>(null)

  useEffect(() => {
    if (messages?.length > 0) {
      const scroll = ref?.current?.scrollHeight
      ref?.current?.scrollTo(0, scroll)
    }
  }, [messages?.length, ref?.current?.scrollHeight])

  return (
    <div className={['area-all', styles.wrap].join(' ')} style={{ padding: 0 }}>
      <div className={styles.container} ref={ref}>
        {messages?.map((message: any, index: any) => (
          <ChatItem onCallModalConfirm={onCallModalConfirm} key={index} message={message} showTaxText={showTaxText} hasTaxCode={hasTaxCode}/>
        ))}
      </div>
    </div>
  )
}

export default ChatBox
