/* eslint-disable @next/next/no-img-element */
import moment from 'moment'
import React, { useEffect, useRef, useState } from 'react'
import nl2br from 'react-nl2br'
import ReactDomServer from 'react-dom/server';
import clientResource from 'services/clientResource'
import { isPdf, isPicture } from 'utils/jobConstant/fileChecker'
import { generateRandomString, getMessageTemplate, replaceURLs, templateType } from 'utils/jobConstant/messageTemplate'
import SuccessMessage from '~/client/error/SuccessMessage'
import AddFeeModal from '../Modal/MessageModal/AddFeeModal'
import AddInvoiceDetailModal from '../Modal/MessageModal/AddInvoiceDetailModal'
import AddSettlementDetailModal from '../Modal/MessageModal/AddSettlementDetailModal'
import ConfirmModal from '../Modal/MessageModal/ConfirmModal'
import JobMessageAlertModal from '../Modal/MessageModal/JobMessageAlertModal'
import JobPromptPaymentModal from '../Modal/MessageModal/JobPromptPaymentModal'
import style from './styleCastManager.module.css'
import { useRouter } from 'next/router'

const JobMessage = ({ data, job, dataJob }: any) => {
  const [showConfirm, setShowConfirm] = useState(false)
  const [file, setFile] = useState<File>()
  const [isOpen, setIsOpen] = useState()
  const [showSendFile, setShowSendFile] = useState(false)
  const [openLink, setOpenLink] = useState(false)
  const [inputMessage, setInputMessage] = useState('')
  const [openJobAddSettlementDetailModal, setOpenJobAddSettlementDetailModal] = useState(false)
  const [openJobAddInvoiceDetailModal, setOpenJobAddInvoiceDetailModal] = useState(false)
  const [openAddFeeModal, setOpenAddFeeModal] = useState(false)
  const [openAlert, setOpenAlert] = useState(false)
  const [openJobPromptPaymentModal, setOpenJobPromptPaymentModal] = useState(false)
  const [success, setSuccess] = useState(false)
  const [messageId, setMessageId] = useState()
  const [messageTime, setMessageTime] = useState()
  const [status, setStatus] = useState('')
  const messageArea = useRef(document.createElement('div'))
  const [messageLists, setMessageLists] = useState<any[]>([])
  const [disableCancel, setDisableCancel] = useState<boolean>(false)

  const router = useRouter()
  for (let i = 0; i < messageLists.length; i++) {
    messageLists[i].hasPdf = isPdf(messageLists[i].img)
    messageLists[i].hasPicture = isPicture(messageLists[i].img)
  }
  const fetIsOpen = async () => {
    const result = await clientResource.getIncreaseRemunerationOpenFlag(data.id, job.jobType)
    setIsOpen(result?.data?.isopen)
  }
  const fetchMessage = async () => {
    if (job.jobType == 0 && data.id != null) {
      const result = await clientResource.getMesssage(data.id)
      setMessageLists(result?.data || {})
    } else if (job.jobType == 1 && data.id != null) {
      const result = await clientResource.getOfferMesssage(data.id)
      if (result?.data?.length >= 5 && result?.data[0]?.offerStatus == 8) {
        setOpenJobPromptPaymentModal(true)
      }
      setMessageLists(result?.data || [])
    }
    for (var i = 0; i < messageLists.length; i++) {
      messageLists[i].hasPdf = isPdf(messageLists[i].img)
      messageLists[i].hasPicture = isPicture(messageLists[i].img)
    }
    addRedirect()
  }

  const handleRemoveFile = () => {
    setFile(undefined)
    const uploadImg = document.querySelector('#upload_img')
    if (uploadImg) {
      uploadImg.textContent = ''
    }
    const uploadImgSP = document.querySelector('#upload_imgSP')
    if (uploadImgSP) {
      uploadImgSP.textContent = ''
    }
  }

  useEffect(() => {
    const fetchdata = async (jobId: any, modelId: any) => {
      const rs = await clientResource.getCheckJobCancelCast(jobId, modelId)
      const checkCancle = rs?.jobCancel || false
      setDisableCancel(checkCancle)
    }

    const modelId = data?.userId
    const jobId = job?.id
    if (modelId && jobId) {
      fetchdata(jobId, modelId)
    }
  }, [data?.userId, job?.id])

  const sendMessage = async () => {
    setShowConfirm(false)
    if (file && file.size > 10e6) {
      setOpenAlert(true)
      return
    }
    const message = replaceURLs(inputMessage)
    let fileName = null
    const validImageTypes = ['image/gif', 'image/jpeg', 'image/png']
    if (!validImageTypes.includes(file?.type || '')) {
      fileName = generateRandomString(12)
    }
    let request_id = messageLists[0].subscriberId != null ? messageLists[0].subscriberId : messageLists[0].offerId
    const messageSendData = {
      clientId: messageLists[0].clientId,
      senderId: messageLists[0].clientId,
      receiverId: request_id,
      subscriberNickname: data.nickname,
      clientName: messageLists[0].clientName,
      message: message,
      img: file,
      senderDatetime: new Date(),
      senderType: 1,
      fileName,
      subscriberId: request_id,
    }
    const messageSendDataOffer = {
      clientId: messageLists[0].clientId,
      senderId: messageLists[0].clientId,
      receiverId: request_id,
      subscriberNickname: data.nickname,
      clientName: messageLists[0].clientName,
      message: message,
      img: file,
      senderDatetime: new Date(),
      senderType: 1,
      fileName,
      offerId: request_id,
    }
    if (messageLists[0].subscriberId != null) {
      const result = await clientResource.editJobMessage(messageSendData)
      if (result.status == 200) {
        setSuccess(true)
        setInputMessage('')
        setFile(undefined)
        const uploadImg = document.querySelector('#upload_img')
        if (uploadImg) {
          uploadImg.textContent = ''
        }
        setStatus('')
      }
    } else {
      const result = await clientResource.editOfferMessage(messageSendDataOffer)
      if (result.status == 200) {
        setSuccess(true)
        setInputMessage('')
        setFile(undefined)
        const uploadImg = document.querySelector('#upload_img')
        if (uploadImg) {
          uploadImg.textContent = ''
        }
        setStatus('')
      }
    }
  }

  const handleShowConfirm = () => {
    if (disableCancel) {
      return
    }
    if ((file && file.size > 10e6) || (file && file.type.match('video.*')) || (file && file.type.match('audio.*'))) {
      setOpenAlert(true)
      return
    }
    setShowConfirm(true)
  }

  useEffect(() => {
    messageArea.current.scrollTo(0, messageArea.current.scrollHeight)
  }, [messageLists, success])

  useEffect(() => {
    fetchMessage()
    fetIsOpen()
  }, [success])
  const _messageList = [...messageLists]
  let messageList = _messageList.sort((a, b) => {
    if (a.id < b.id) return -1
    if (a.id > b.id) return 1
    return 0
  })

  const dowloadFile = function (message: any) {
    window.location.href = window.location.origin + '/download/file/' + message.id
  }

  const handleChangeFile = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file: File | undefined = e.target.files?.[0]
    const fileName = file?.name || ''
    setFile(file)
    const uploadImg = document.querySelector('#upload_img')
    if (uploadImg) {
      uploadImg.textContent = fileName
    }
  }

  const handleChangeFileSP = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file: File | undefined = e.target.files?.[0]
    if (file) {
      const fileName = file?.name || ''
      setFile(file)
      const uploadImg = document.querySelector('#upload_imgSP')
      if (uploadImg) {
        uploadImg.textContent = fileName
      }
    }
  }

  const templateSelect = (e: React.ChangeEvent<HTMLSelectElement>) => {
    if (data.nickname == null) {
      data.nickname = data.subscriberNickname
    }
    let template = getMessageTemplate(e.target.value, job.jobName, data.nickname) || ''
    setInputMessage(template)
    setStatus(e.target.value)
  }
  const addRedirect = () => {
    const elements = document.getElementsByClassName('linkId')
    if (elements) {
      Array.from(elements).forEach((element: any) => {
        const url = element.href
        element.addEventListener('click', () => {
          if (url.includes('tabReport=true')) {
            sessionStorage.setItem('tabDraftList', '2')
          } else {
            sessionStorage.setItem('tabDraftList', '1')
          }
          sessionStorage.setItem('tabJobManager', '4')
          sessionStorage.setItem('profileCode', `${data.profileCode}`)
          sessionStorage.setItem('onReload', 'true')
          router.reload()
        })
      })
    }
  }

  const convertMessage = (message: string) => {
    if (message && message.trim().length > 0) {
      const regex =
        /(\[link(?:\s+title\s*=\s*'([^']+)')?(?:\s+color\s*=\s*'([^']+)')?(?:\s+bold\s*=\s*'([^']+)')?\s*\])(((?!\[\/link\]).)*)(\[\/link\])/g
      return message.replace(regex, (match, p1, p2, p3, p4, p5) => {
        const fontWeight = p4 ? 'bold' : 'normal'
        return (
          '<a class="' +
          (p5 ? 'linkId' : '') +
          '" href="' +
          p5 +
          '"style=" text-decoration: underline;color:' +
          (p3 ? p3 : 'inherit') +
          '; font-weight:' +
          fontWeight +
          '">' +
          (p2 ? p2 : p5) +
          '</a>'
        )
      })
    }
    return message
  }

  const convertMessageAnchorTag = (message: string) => {
    return message.replace(
      /(\[link\])(((?!\[\/link\]).)*)(\[\/link\])/g,
      '<a href="$2" target="_blank" style="text-decoration: underline"><button style="padding: 12px;border-radius: 3px;background-color: #51b8b9;color: #fff;font-family: HiraginoSans-W6 !important;font-size: 13px;width: 160px;font-weight: normal;">指名オファーを作成</button></a>'
    )
  }

  const handleFile = () => {
    console.log(inputMessage || disableCancel ? true : false)
    return inputMessage || disableCancel ? true : false
  }

  const handleInputMessage = () => {
    return file ? true : false
  }

  return (
    <>
      <div className={style['block']}>
        <div className={style['offer-cast__message']}>
          {messageList.length != 0 && (
            <div id="messageArea" className={style['offer-cast__message--box']} ref={messageArea}>
              <div className={style['offer-cast__message--box__inner']}>
                {messageList.map((messageList, index: any) => (
                  <div key={index} className={style['offer-cast__message--box__repeat']}>
                    {messageList.senderType != 1 && messageList.senderType != -1 && (
                      <div className={style['balloon']}>
                        <figure className={style['balloon-image-left']}>
                          {messageList.senderType != 0 && messageList.senderType != 3 && (
                            <img src={data.imagePath} alt="no-img2" />
                          )}
                          {messageList.senderType == 0 && <img src="/images/icon_admin.png" alt="" />}
                          {messageList.senderType == 3 && <img src="/images/icon_production.png" alt="" />}
                        </figure>
                        <div className={style['balloon-text-right']}>
                          {messageList.hasPicture && (
                            <p>
                              <a
                                href={`/uploaded/message/${messageList.id}/${messageList.img}`}
                                target="_blank"
                                rel="noreferrer"
                              >
                                <img
                                  src={`/uploaded/message/${messageList.id}/${messageList.img}`}
                                  className={[style['img-block'], style['lazyloaded']].join(' ')}
                                  alt=""
                                />
                              </a>
                            </p>
                          )}
                          {messageList.hasPdf && (
                            <p>
                              <a onClick={() => dowloadFile(messageList)}>
                                <img
                                  src="/images/file_icon.png"
                                  className={[style['img-block'], style['icon-file']].join(' ')}
                                  alt=""
                                />
                                {messageList.fileName && (
                                  <span className={style['title-file']}>{messageList.fileName}</span>
                                )}
                              </a>
                            </p>
                          )}
                          {messageList.message && (
                            <p
                              style={{ whiteSpace: 'pre-wrap', fontSize: '12px' }}
                              dangerouslySetInnerHTML={{ __html: convertMessage(messageList.message) }}
                            />
                          )}
                          {messageList.castAcknowledgmentFlag == 0 && messageList.adminApprovalFlag == 1 && (
                            <p>
                              <br />
                              [ステータス]
                              <br />
                              キャスト返答待ち
                            </p>
                          )}
                          {messageList.adminApprovalFlag == 1 &&
                            messageList.castAcknowledgmentFlag == 1 &&
                            messageList.completeSettlementFlag == 0 &&
                            messageList.clientAccountType == 1 &&
                            messageList.clientPaymentType == 1 &&
                            messageList.paymentTiming == 1 &&
                            messageList.id == messageList.increaseRemunerationMessageId && (
                              <a
                                className={style['message-increase-btn']}
                                onClick={() => {
                                  setMessageId(messageList.id)
                                  setMessageTime(messageList.senderDatetime)
                                  setOpenJobAddSettlementDetailModal(!openJobAddSettlementDetailModal)
                                }}
                              >
                                決済する
                              </a>
                            )}
                          {messageList.adminApprovalFlag == 1 &&
                            messageList.castAcknowledgmentFlag == 1 &&
                            messageList.completeSettlementFlag == 0 &&
                            (messageList.clientAccountType != 1 || messageList.clientPaymentType != 1) &&
                            messageList.paymentTiming == 1 &&
                            messageList.id == messageList.increaseRemunerationMessageId && (
                              <a
                                className={style['message-increase-btn']}
                                onClick={() => {
                                  setMessageId(messageList.id)
                                  setOpenJobAddInvoiceDetailModal(!openJobAddInvoiceDetailModal)
                                }}
                              >
                                決済する
                              </a>
                            )}
                          {messageList.castAcknowledgmentFlag == 1 &&
                            messageList.adminApprovalFlag == 1 &&
                            messageList.completeSettlementFlag == 1 && (
                              <p style={{ fontSize: '12px' }}>
                                <br />
                                [ステータス]
                                <br />
                                決済済み
                              </p>
                            )}
                        </div>
                        <div className={style['balloon-text-right__day']}>
                          <p className={style['balloon-text-right__day--item']}>
                            {moment(messageList.senderDatetime).format('YYYY/MM/DD HH:mm')}
                          </p>
                        </div>
                      </div>
                    )}

                    {messageList.senderType == -1 && (
                      <div className={style['messages-detail__notimsg']}>
                        <p className={style['messages-detail__notimsg__text']} dangerouslySetInnerHTML={{ __html: convertMessageAnchorTag(ReactDomServer.renderToStaticMarkup(nl2br(messageList.message))) }} />
                        <span className={style['messages-detail__notimsg__date']}>
                          {moment(messageList.senderDatetime).format('YYYY/MM/DD HH:mm')}
                        </span>
                      </div>
                    )}

                    {messageList.senderType == 1 && (
                      <div className={style['balloon']}>
                        {messageList.clientIcon && (
                          <figure className={style['balloon-image-right']}>
                            <img
                              src={`/uploaded/client/${messageList.clientId}/${messageList.clientToken}/${messageList.clientIcon}`}
                              alt=""
                            />
                          </figure>
                        )}
                        {!messageList.clientIcon && (
                          <figure className={style['balloon-image-right']}>
                            <img src="/images/client/icon_noImage_register.png" alt="" />
                          </figure>
                        )}
                        <div className={style['balloon-text-left']}>
                          {messageList.hasPicture && (
                            <p>
                              <a
                                href={`/uploaded/message/${messageList.id}/${messageList.img}`}
                                target="_blank"
                                rel="noreferrer"
                              >
                                <img
                                  src={`/uploaded/message/${messageList.id}/${messageList.img}`}
                                  className={[style['img-block'], style['lazyloaded']].join(' ')}
                                  alt=""
                                />
                              </a>
                            </p>
                          )}
                          {messageList.hasPdf && (
                            <p>
                              <a onClick={() => dowloadFile(messageList)}>
                                <img
                                  src="/images/file_icon.png"
                                  className={[style['img-block'], style['icon-file']].join(' ')}
                                  alt=""
                                />
                                {messageList.fileName && (
                                  <span className={style['title-file']}>{messageList.fileName}</span>
                                )}
                              </a>
                            </p>
                          )}
                          {messageList.message && (
                            <p
                              style={{ whiteSpace: 'pre-wrap', fontSize: '12px' }}
                              dangerouslySetInnerHTML={{ __html: convertMessage(ReactDomServer.renderToStaticMarkup(messageList.message)) }}
                            />
                          )}
                          {messageList.readFlg && (
                            <div className={[style['balloon-text-left__read'], style['sp']].join(' ')}>
                              <p className={style['balloon-text-left__read--item']}>既読</p>
                            </div>
                          )}
                        </div>
                        <div className={style['balloon-text-left__day']}>
                          <p className={style['balloon-text-left__day--item']}>
                            {moment(messageList.senderDatetime).format('YYYY/MM/DD HH:mm')}
                          </p>
                        </div>
                        {messageList.readFlg && (
                          <div className={[style['balloon-text-left__read'], style['pc']].join(' ')}>
                            <p className={style['balloon-text-left__read--item']}>既読</p>
                          </div>
                        )}
                      </div>
                    )}
                  </div>
                ))}
              </div>
            </div>
          )}

          {messageList.length == 0 && (
            <div className={style['offer-cast__message--box']}>
              <div className={style['messages-detail__notimsg']}>
                <p className={style['messages-detail__body__text__main']}>メッセージはまだありません</p>
                <p className={style['messages-detail__body__text__sub']}>
                  ※メールアドレスや個人情報のやり取りはしないでください。
                  <br />
                  ※募集オファーの場合決済完了前のユーザーは、定型文のみの返信です。
                </p>
              </div>
            </div>
          )}

          <div className={style['offer-cast__message--bottomframe']}>
            <div className={[style['message-bottom__block'], style['pc']].join(' ')}>
              <div className={style['message-input']}>
                <div className={style['message-input__inner']}>
                  <div className={style['message-input__item1']}>
                    <li className={style['message-input__item1__item']}>
                      <a
                        className={`${style['message-input__item1--money']} ${
                          handleFile() ? style['is-select-message'] : ''
                        }`}
                        style={{
                          backgroundImage: handleFile()
                            ? 'url("/images/client/icon_img_gray.png")'
                            : 'url("/images/client/icon_img_green.png")',
                        }}
                      >
                        <span
                          className={style['menutips']}
                          style={{ width: '350px', display: handleFile() ? 'none' : 'block' }}
                        >
                          送信できるファイル形式は、10MB以下の
                          <br />
                          jpg、gif、png、pdf、txt、doc、xls、ppt、zipです。
                          <br />
                          ファイルとメッセージは別々に送信してください。
                        </span>
                        <label
                          htmlFor="picture"
                          style={{
                            cursor: disableCancel ? 'not-allowed' : 'pointer',
                            color: handleFile() ? '#ccc' : '#56b8b8',
                            pointerEvents: handleFile() ? 'none' : 'auto',
                          }}
                        >
                          ファイルの挿入
                        </label>
                      </a>
                      <input
                        type="file"
                        id="picture"
                        style={{ display: 'none' }}
                        onChange={handleChangeFile}
                        onClick={
                          (event: React.MouseEvent<HTMLInputElement, MouseEvent>) => {
                            const element = event.target as HTMLInputElement
                            element.value = ''
                          }
                        }
                        accept=".png, .jpg, .jpeg, .gif, .doc, .docx, .xls, .xlsx, .ppt, .pptx, .pdf, .txt, .zip"
                        disabled={disableCancel}
                      />
                    </li>
                    <li className={style['message-input__item1__item']}>
                      <a
                        className={[style['message-input__item1--money'], !isOpen ? style['disabled'] : ''].join(' ')}
                        onClick={() => {
                          if (disableCancel) {
                            return
                          }
                          if (isOpen) {
                            setOpenAddFeeModal(!openAddFeeModal)
                          }
                        }}
                        style={{ marginLeft: '24px', cursor: disableCancel ? 'not-allowed' : 'pointer' }}
                      >
                        <span className={style['menutips']}>報酬の増額は決済後に可能になります。</span>
                        報酬の増額
                      </a>
                    </li>
                  </div>
                  <p id="upload_img" style={{ display: 'inline-block', marginTop: '5px', fontSize: '12px' }}></p>
                  {file && (
                    <a onClick={handleRemoveFile} style={{ cursor: 'pointer', color: '#32BBB7', marginLeft: '5px' }}>
                      [×]
                    </a>
                  )}
                  <div className={style['message-input__button']}>
                    <a
                      className={[
                        style['message-input__button--item'],
                        !(file || inputMessage) ||
                        (job.jobType == 0 && (data.subscriberStatus == 4 || data.subscriberStatus == 5)) ||
                        (job.jobType == 1 &&
                          (data.subscriberStatus == 2 || data.subscriberStatus == 3 || data.subscriberStatus == 4 || data.subscriberStatus == 11))
                          ? style['disabled']
                          : '',
                      ].join(' ')}
                      onClick={handleShowConfirm}
                    >
                      メッセージを送信
                    </a>
                  </div>
                </div>
                <div className={style['message-input__item2']}>
                  <p className={style['message-input__item2--text']}>定型文を使用</p>
                  <div className={style['message-input__item2--regidate']}>
                    <select
                      id="defaultMess"
                      onChange={templateSelect}
                      value={status}
                      disabled={handleInputMessage() || disableCancel}
                      style={{ backgroundColor: handleInputMessage() ? '#efefef' : '' }}
                    >
                      <option value="">-- 選択してください --</option>
                      {Object.keys(templateType).map((key: string) => (
                        <option key={key} value={key}>
                          {templateType[key]}
                        </option>
                      ))}
                    </select>
                  </div>
                </div>
                <div className={style['message-input__item3']}>
                  <div className={style['message-input__item3--message']}>
                    <textarea
                      disabled={handleInputMessage() || disableCancel}
                      readOnly={handleInputMessage()}
                      style={{ backgroundColor: handleInputMessage() ? '#efefef' : '' }}
                      onChange={(e) => {
                        setInputMessage(e.target.value)
                      }}
                      value={inputMessage}
                      placeholder="メッセージを入力してください。"
                    ></textarea>
                  </div>
                  <p className={style['message-input__item3--text']}>
                    ※メールアドレスや個人情報のやり取りはしないでください。
                  </p>
                  <p className={style['message-input__item3--text2']}>
                    ※添付ファイルがある場合、メッセージとは別に添付ファイルのみで送信してください。
                  </p>
                  <p className={style['message-input__item3--text3']}>
                    ※送信できるファイル形式について
                    <a
                      className={style['message-guide--link']}
                      rel="noreferrer"
                      target="_blank"
                      href="https://guide.cloudcasting.jp/faq/messagefile/"
                    >
                      詳しくはこちら
                    </a>
                    をご覧ください。
                  </p>
                </div>
              </div>
            </div>

            <div className={[style['messages-spinput'], style['sp']].join(' ')}>
              <div className={style['messages-spinput__col1']}>
                <textarea
                  disabled={handleInputMessage() || disableCancel}
                  readOnly={handleInputMessage() || disableCancel}
                  style={{ backgroundColor: handleInputMessage() ? '#efefef' : '' }}
                  cols={30}
                  rows={10}
                  value={inputMessage}
                  onChange={(e) => {
                    setInputMessage(e.target.value)
                    setShowSendFile(false)
                  }}
                  placeholder="メッセージを入力してください。"
                ></textarea>
              </div>
              <div className={style['messages-spinput__col2']}>
                <a
                  className={[style['messages-spinput__send'], !(file || inputMessage) ? style['disabled'] : ''].join(
                    ' '
                  )}
                  onClick={handleShowConfirm}
                ></a>
                <a
                  className={style['messages-spinput__attach']}
                  style={{
                    pointerEvents: handleFile() ? 'none' : 'auto',
                    backgroundColor: handleFile() ? '#ccc' : '#858b94',
                  }}
                  onClick={() => {
                    setOpenLink(false)
                    setShowSendFile(!showSendFile)
                  }}
                ></a>
              </div>
            </div>

            <div style={{ display: showSendFile ? 'block' : 'none' }}>
              <div className={[style['messages-spattach'], style['sp']].join(' ')}>
                <div className={style['messages-spattach__prev']}>
                  <a onClick={() => setShowSendFile(false)}>戻る</a>
                </div>
                <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'center' }}>
                  <label className={style['messages-spattach__wrap']} htmlFor="picture-sp" style={{ width: '100%' }}>
                    <a className={style['messages-spattach__file']}>
                      <img src="/images/client/icon_file_gray.png" alt="" />
                      <span style={{ textAlign: 'center' }}>
                        ファイルを追加
                        <br />
                        （JPG / GIF / PNG / PDF ）
                      </span>
                    </a>
                    <input
                      type="file"
                      onChange={handleChangeFileSP}
                      onClick={
                        (event: React.MouseEvent<HTMLInputElement, MouseEvent>) => {
                          const element = event.target as HTMLInputElement
                          element.value = ''
                        }
                      }
                      accept=".png, .jpg, .jpeg, .gif, .doc, .docx, .xls, .xlsx, .ppt, .pptx, .pdf, .txt, .zip"
                      id="picture-sp"
                      style={{ display: 'none' }}
                    />
                  </label>
                  <div>
                    <p id="upload_imgSP" style={{ display: 'inline-block', fontSize: '12px' }}></p>
                    {file && (
                      <a onClick={handleRemoveFile} style={{ cursor: 'pointer', color: '#32BBB7', marginLeft: '5px' }}>
                        [×]
                      </a>
                    )}
                  </div>
                </div>
              </div>
            </div>

            {openLink && (
              <div className={[style['messages-spadlink'], style['sp']].join(' ')}>
                <div className={style['messages-spadlink__prev']}>
                  <a onClick={() => setOpenLink(false)}>戻る</a>
                </div>
                <div className={style['messages-spadlink__wrap']}>
                  <input
                    id="urlArea-sp"
                    type="text"
                    className={style['messages-spadlink__input']}
                    placeholder="リンクURLを入力"
                  />
                  <a className={style['messages-spadlink__submit']}>挿入する</a>
                </div>
              </div>
            )}
          </div>
        </div>
      </div>
      {showConfirm && <ConfirmModal onConfirm={sendMessage} onClose={() => setShowConfirm(false)} />}
      {openJobAddSettlementDetailModal && (
        <AddSettlementDetailModal
          subscriber={data}
          subscriberId={messageLists[0].subscriberId != null ? messageLists[0].subscriberId : messageLists[0].offerId}
          job={job}
          messageId={messageId}
          data={dataJob}
          onClose={() => setOpenJobAddSettlementDetailModal(false)}
        />
      )}
      {openJobAddInvoiceDetailModal && (
        <AddInvoiceDetailModal
          job={job}
          messageId={messageId}
          messageTime={messageTime}
          subscriber={data}
          open={openJobAddInvoiceDetailModal}
          onClose={() => setOpenJobAddInvoiceDetailModal(false)}
        />
      )}
      {openAddFeeModal && (
        <AddFeeModal
          data={job}
          id={data.id}
          subscriber={data}
          open={openAddFeeModal}
          onClose={() => setOpenAddFeeModal(false)}
        />
      )}
      {openAlert && <JobMessageAlertModal onClose={() => setOpenAlert(false)} />}
      {openJobPromptPaymentModal && <JobPromptPaymentModal onClose={() => setOpenJobPromptPaymentModal(false)} />}
      {success && (
        <SuccessMessage
          onClose={() => setSuccess(false)}
          text={'メッセージが送信されました'}
          onSuccess={fetchMessage}
        />
      )}
    </>
  )
}

export default JobMessage
