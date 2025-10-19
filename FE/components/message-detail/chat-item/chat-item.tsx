import React from 'react'
import useMessage from '../../../hooks/useMessage'
import { formatCurrency, formatDate, formtSilderImageUrl } from '../../../utils/formats'

import styles from './chat-item.module.css'

const ChatItem = ({ message, onCallModalConfirm, showTaxText, hasTaxCode }: any) => {
  const { messageData } = useMessage()

  const handleOk = () => {
    onCallModalConfirm({
      type: 1,
      show: true,
      content: '報酬増額を了承いたします。よろしいですか？',
      title: '増額申請への回答',
      id: message?.id,
    })
  }

  const handleCancel = () => {
    onCallModalConfirm({
      type: 2,
      show: true,
      content: '報酬増額を拒否いたします。よろしいですか？',
      id: message?.id,
      title: '増額申請への回答',
    })
  }
  const handleDownloadFile = () => {
    window.location.href = window.location.origin + '/download/file/' + message.id
  }

  const calcFee = (ratio: number, fee: number, increaseType: number, showTaxText: boolean, hasTaxCode: boolean) => {
    if (increaseType == 2) {
      return fee;
    }
    if (!hasTaxCode || showTaxText) {
      return Math.floor(fee * (ratio / 100))
    }

    return Math.floor(fee * 1.1 * (ratio / 100))
  }
  const renderImage = () => {
    if (message?.clientIcon && message?.senderType === 1) {
      return `/uploaded/client/${message?.clientId}/${message?.clientToken}/${message?.clientIcon}`
    }

    if (!message?.clientIcon && message?.senderType == 1) {
      return '/images/client/icon_noImage_register.png'
    }

    if (message?.senderType == 0) {
      return '/images/icon_admin.png'
    }

    if (message?.senderType == 3) {
      return '/images/icon_production.png'
    }

    if (message?.senderType == 2) {
      return messageData?.data?.auth?.obj?.imagePath
    }
  }

  const convertMessage = (message: string) => {
    if (message && message.trim().length > 0) {
      const regex =
        /(\[link(?:\s+title\s*=\s*'([^']+)')?(?:\s+color\s*=\s*'([^']+)')?(?:\s+bold\s*=\s*'([^']+)')?\s*\])(((?!\[\/link\]).)*)(\[\/link\])/g
      return message
        .replace(regex, (match, p1, p2, p3, p4, p5) => {
          const fontWeight = p4 ? 'bold' : 'normal'
          return (
            '<a href="' +
            p5 +
            '" style=" text-decoration: underline;' +
            (p3 ? 'color:' + p3 : '') +
            '; font-weight:' +
            fontWeight +
            '">' +
            (p2 ? p2 : p5) +
            '</a>'
          )
        })
        .replaceAll('\n', '<br />')
    }
    return message
  }

  const regex = /\\n|\[\/*link]/g

  const displayMessage = () => {
    if (message?.messageDesignCode === 'remuneration') {
      return (
        <div className={styles.increase}>
          <div className={styles.increasePrice}>
            <div className={styles.increaseLabel}> 報酬増額</div>＋
            {formatCurrency(calcFee(messageData?.data?.auth?.obj?.castFeeRatio, message?.addFee, message?.increaseType, showTaxText, hasTaxCode))
              ? formatCurrency(calcFee(messageData?.data?.auth?.obj?.castFeeRatio, message?.addFee, message?.increaseType, showTaxText, hasTaxCode))
              : ''}
            円{showTaxText && <span>（税込）</span>}
            {!showTaxText && hasTaxCode && <span>（消費税込み）</span>}
          </div>
          <div className={styles.increaseCondition}>
            <div style={{ paddingBottom: '10px' }}>
              <div className={styles.conditionLabel}>報酬条件</div>
              <p
                className={styles.conditionValue}
                dangerouslySetInnerHTML={{
                  __html: convertMessage(message?.increaseCondition),
                }}
              ></p>
            </div>
            {!showTaxText && message?.increaseType == 2 && (
              <div style={{ paddingTop: '10px', borderTop: '1px solid #dddddd' }}>
                <div>
                  <p>この増額は実費分の増額です。</p>
                  <p>なお、CCサービス利用料のご負担は発生いたしません。</p>
                </div>
              </div>
            )}
          </div>
          <div className={[styles.btnGroup, message?.castAcknowledgmentFlag !== 0 ? styles.disabled : ''].join(' ')}>
            <button className={styles.btnCancel} onClick={handleCancel}>
              否認する
            </button>
            <button className={styles.btnOk} onClick={handleOk}>
              承諾する
            </button>
          </div>
        </div>
      )
    }

    if (message?.fileName) {
      return (
        <p className={styles.text}>
          <a onClick={handleDownloadFile} style={{ display: 'flex', alignItems: 'center' }}>
            <img src="/images/file_icon.png" alt="" className={styles.iconFile} />
            <span className={styles.linkDownload}>{message?.fileName}</span>
          </a>
        </p>
      )
    }
    if (message?.img) {
      return (
        <>
          <div className={styles.text}>
            <img src={`/uploaded/message/${message?.id}/${message?.img}`} style={{ width: 300 }} />
          </div>
          {message?.message && (
            <p
              className={styles.text}
              dangerouslySetInnerHTML={{
                __html: convertMessage(message?.message),
              }}
            ></p>
          )}
        </>
      )
    }

    return (
      <p
        className={styles.text}
        dangerouslySetInnerHTML={{
          __html: convertMessage(message?.message),
        }}
      ></p>
    )
  }

  return (
    <>
      {message?.senderType !== -1 && (
        <div className={[styles.container, message?.senderType === 2 ? styles.sender : ''].join(' ')}>
          <div className={styles.image} style={{ backgroundImage: `url(${formtSilderImageUrl(renderImage())})` }}></div>
          <div className={styles.content}>
            {displayMessage()}
            <div className={styles.dateSend}>{formatDate(message?.senderDatetime)}</div>
          </div>
        </div>
      )}
      {message?.senderType === -1 && (
        <div className={styles.container} style={{ flexDirection: 'column' }}>
          <p
            className={styles.note}
            dangerouslySetInnerHTML={{
              __html: convertMessage(message?.message),
            }}
          ></p>
          <div className={styles.dateSend} style={{ textAlign: 'center' }}>
            {formatDate(message?.senderDatetime)}
          </div>
        </div>
      )}
    </>
  )
}

export default ChatItem
