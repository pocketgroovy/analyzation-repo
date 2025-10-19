import { useRouter } from 'next/router'
import React, { useEffect, useMemo, useState } from 'react'
import _ from 'lodash'

import ConfirmMessage from '../../../../components/cast-message/confirm-message/confirm-message'
import CastLayout from '../../../../components/layouts/cast-layout/cast-layout'
import ChatBox from '../../../../components/message-detail/chat-box/chat-box'
import ErrorModal from '../../../../components/message-detail/error-modal/error-modal'
import HeadMessage from '../../../../components/message-detail/head-message/head-message'
import MessageActions from '../../../../components/message-detail/message-actions/message-actions'
import useMessageDetail from '../../../../hooks/useMesageDetail'
import { formatAuthToken } from '../../../../utils/formats'
import { GetServerSideProps } from 'next'
import useMessage from '../../../../hooks/useMessage'
import MessageWarning from '../../../../components/message-detail/message-warning/message-warning'
import SideBar from '~/cast-message/sidebar'
import style from '../../style.module.css'
import CastReport from '~/cast-report'
import snsPostResource from 'services/snsPostResource'
import jobWorkingTimeResource from 'services/jobWorkingTimeResource'
import modelResourceApi from '../../../../services/modelResource'

const OfferMessage = ({ xsrfToken, sessionToken, host, configApi }: any) => {
  const { getListMessage, messageDetailData, updateAcknowledgment, sendMessage, fetchDetailJob } = useMessageDetail()
  const [messageList, setMessageList] = useState<any>([])
  const [modal, setModal] = useState<any>({ content: '', show: false, title: '', onOk: () => {}, onCancel: () => {} })
  const [errorModal, setErrorModal] = useState<any>({ show: false, content: '', title: '', displayCloseBtn: false })
  const [messageForm, setMessageForm] = useState<any>({})
  const { getMessageData, messageData } = useMessage()
  const [modalWarning, setModalWarning] = useState({ show: false, data: { checked: false } })
  const [tab, setTab] = useState(2)
  const [listPost, setListPost] = useState()
  const [disableCancel, setDisableCancel] = useState<boolean>(false)
  let [showTaxText, setShowTaxText] = useState<boolean>(false)
  let [hasTaxCode, setHasTaxCode] = useState(false);

  const router = useRouter()
  const id = router?.query?.id
  const urlRegex = /(((https?:\/\/)|(http\.))[^\s]+)/g
  const mileStoneDate = new Date(2023, 9, 1);

  const validateMessage = () => {
    let flag: boolean = true

    const TypeFileUpload = ['image/jpeg', 'image/png', 'image/gif', 'image/jpg', 'image/jpg']
    if (messageForm?.file && !TypeFileUpload.some((type: string) => messageForm?.file?.type === type)) {
      flag = false
      setErrorModal({
        show: true,
        content: '指定された拡張子（PNG/JPG/JPEG/GIF）ではありません。',
        displayCloseBtn: false,
      })
      return flag
    }

    if (messageForm?.file?.size > 10485760) {
      //check size of file
      setErrorModal({ show: true, content: '画像サイズが上限を超えています', displayCloseBtn: false })
      flag = false
      return flag
    }

    return flag
  }

  const handleCallModalConfirm = (dataModal: any) => {
    setModal({
      ...modal,
      onOk: () => handleOkClick(dataModal?.type, dataModal?.id),
      onCancel: handleCloseModal,
      ...dataModal,
    })
  }
  const handleOkClick = (status: number, id: string | number) => {
    handleCloseModal()

    updateAcknowledgment(
      { id, status, xsrfToken, cookie: formatAuthToken(sessionToken, xsrfToken), host },
      () => {
        fetchData()
        setErrorModal({
          show: true,
          title: '増額申請への回答',
          content: '増額申請に回答しました。',
        })
      },
      () => {
        setErrorModal({
          show: true,
          title: 'エラーが発生しました',
          content: '500 &nbsp;<br /> 時間をおいてもう一度操作してください。',
        })
      }
    )
  }
  const handleCloseModal = () => {
    setModal({ show: false })
  }

  const handleSendMessage = (callback: any = null) => {
    let messageText = ''
    let params: any = {}
    if (validateMessage()) {
      if (messageForm?.message) {
        messageText = messageForm?.message?.replace(urlRegex, (url: string) => {
          if (url.includes('[/link]')) {
            return url
          }
          return '[link]' + url + '[/link]'
        })
      }

      const messageSample = { ...messageDetailData?.detailJob?.messages?.obj }

      params.message = {
        subscriberId: messageSample?.subscriberId,
        clientId: messageSample.clientId,
        senderId: messageSample.subscriberId,
        receiverId: messageSample.clientId,
        subscriberNickname: messageSample.subscriberNickname,
        clientName: messageSample.clientName,
        message: messageText,
        ...(messageData?.data?.auth?.imagePath ? { img: messageData?.data?.auth?.imagePath } : {}),
        senderDatetime: new Date(),
        senderType: 2,
      }

      if (messageForm?.file) {
        params.file = messageForm?.file
      }

      if (messageDetailData?.detailJob?.jobType === 1) {
        params.message.offerId = messageDetailData?.detailJob?.messages?.obj?.offerId
      }

      handleCallModalConfirm({
        show: true,
        onOk: () => {
          setModal({ show: false })
          sendMessage(
            { ...params, xsrfToken, cookie: formatAuthToken(sessionToken, xsrfToken), host, callJob: false },
            onSendMessageSuccess,
            onSendMessageError
          )
          if (callback) callback()
        },
        title: 'メッセージ送信',
        content: 'メッセージを送信します。よろしいですか？',
      })
    }
  }

  const onSendMessageSuccess = () => {
    setMessageForm({})
    fetchData()
    setErrorModal({
      show: true,
      title: 'メッセージの送信',
      content: 'メッセージが送信されました。',
      displayCloseBtn: false,
    })
  }

  const onSendMessageError = () => {
    // on send message error
  }

  const handleSendClick = (callback: any = null) => {
    handleSendMessage(callback)
  }

  const fetchDataDetail = () => {
    fetchDetailJob(
      { id, cookie: formatAuthToken(sessionToken, xsrfToken), xsrfToken, host, callJob: false },
      () => {},
      () => {
        router.push('/cast/login-form')
      }
    )
  }

  const fetchData = () => {
    getListMessage(
      { jobId: id, xsrfToken, cookie: formatAuthToken(sessionToken, xsrfToken), jobType: 1, host },
      () => {},
      () => {}
    )
  }

  const fetchListPostDraft = async () => {
    const result = await snsPostResource.getListPostDraft(
      messageDetailData?.detailJob.messages?.obj.jobId,
      messageDetailData?.detailJob.auth?.obj.userId
    )
    if (result?.status == 200) {
      setListPost(result?.data.data)
    }
  }
  const jobId = useMemo(() => {
    if (messageDetailData?.detailJob.messages?.obj.jobId) {
      return messageDetailData?.detailJob.messages?.obj.jobId
    }
    return null
  }, [messageDetailData?.detailJob.messages?.obj.jobId])

  const userId = useMemo(() => {
    if (messageDetailData?.detailJob.auth?.obj.userId) {
      return messageDetailData?.detailJob.auth?.obj.userId
    }
    return null
  }, [messageDetailData?.detailJob.messages?.obj.jobId])
  
  const fetchJobWorkingTime = async () => {
    const resultJobWorkingDate = await jobWorkingTimeResource.getDetail(
      jobId,
      userId
    )

    if (resultJobWorkingDate?.status == 200) {
      setHasTaxCode(resultJobWorkingDate.data.hasTaxCode);
      const workStartDateRaw = resultJobWorkingDate.data.workStartDatetime
      const workStartDate = workStartDateRaw ? new Date(workStartDateRaw) : null;
      if (workStartDate) {
        workStartDate.setHours(0);
        workStartDate.setMinutes(0);
        workStartDate.setSeconds(0);
        workStartDate.setMilliseconds(0);
      }

      const operationStartDateRaw = resultJobWorkingDate.data.operationStartDatetime
      const operationStartDate = operationStartDateRaw ? new Date(operationStartDateRaw) : null;
      if (operationStartDate) {
        operationStartDate.setHours(0);
        operationStartDate.setMinutes(0);
        operationStartDate.setSeconds(0);
        operationStartDate.setMilliseconds(0);
      }


      if (!operationStartDate && workStartDate) {
        if (workStartDate < mileStoneDate) {
          setShowTaxText(true);
        } else {
          setShowTaxText(false);
        }
    } else if (operationStartDate && workStartDate) {
        if (operationStartDate < mileStoneDate) {
          setShowTaxText(true);
        } else {
          setShowTaxText(false);
        }
    }
    }

  }

  const handleChangeWarning = () => {
    let dataModal = { ...modalWarning }
    dataModal.data.checked = !dataModal.data.checked

    const { jobToken, offerId } = messageDetailData?.detailJob?.messages?.obj

    if (dataModal.data.checked) {
      localStorage.setItem(`${jobToken}${offerId}`, 'true')
    }
    setModalWarning(dataModal)
  }

  const handleModalWarning = () => {
    const modalWarningData = { ...modalWarning }
    const { job, jobToken, offerId, subscriberStatus } = messageDetailData?.detailJob?.messages?.obj
    const isDisable = localStorage.getItem(`${jobToken}${offerId}`) === 'true'

    if (!localStorage) return

    if (job?.jobType === 0 || (subscriberStatus !== 7 && subscriberStatus !== 8)) {
      modalWarningData.show = false
    } else {
      modalWarningData.show = !isDisable
    }
    setModalWarning(modalWarningData)
  }
  // useEffect area

  useEffect(() => {
    if (!_.isEmpty(messageDetailData?.detailJob?.messages?.obj)) {
      handleModalWarning()
    }

    if (!_.isEmpty(messageDetailData?.list)) {
      const messages = [...messageDetailData?.list]

      if (messages?.length > 0) {
        const arraySorted = messages.sort((a: any, b: any) => a?.id - b?.id)
        setMessageList(arraySorted)
      }
    }
  }, [messageDetailData])

  useEffect(() => {
    if (id) {
      fetchData()
      getMessageData(
        { cookie: formatAuthToken(sessionToken, xsrfToken), xsrfToken, host },
        () => {},
        () => {}
      )
      fetchDataDetail()
    }
  }, [router])

  useEffect(() => {
    if (Object.keys(messageDetailData.detailJob).length) {
      fetchListPostDraft()
    }
  }, [messageDetailData.detailJob])

  useEffect(() => {
    const fetchJobCancel = async () => {
      const disableCancel = await modelResourceApi.fetchCheckJobCancel(configApi, jobId)
      setDisableCancel(disableCancel?.jobCancel)
    }
    if (jobId) {
      fetchJobCancel()
    }
  }, [configApi, jobId])
  
  useEffect(() => {
    if(jobId && userId) {
      fetchJobWorkingTime()
    }
  }, [jobId, userId])

  return (
    <CastLayout
      isTopReduce={messageData?.data?.auth?.agencyCode !== 'GHHm'}
      auth={messageData?.data?.auth?.obj}
      displayFooter={false}
    >
      <div style={{ marginTop: 54 }}>
      <HeadMessage />
      <div className={style['container']} style={{height: 'auto'}}>
          {tab === 2 && (
            <div style={{ width: '100%' }}>
              <ChatBox onCallModalConfirm={handleCallModalConfirm} messages={messageList} showTaxText={showTaxText} hasTaxCode={hasTaxCode}/>
              <MessageActions
                setMessageForm={setMessageForm}
                messageForm={messageForm}
                onSendClick={handleSendClick}
              />
              <ConfirmMessage
                onOk={modal?.onOk}
                onCancel={modal?.onCancel}
                show={modal?.show}
                content={modal?.content}
                title={modal?.title}
                onClose={() => setModal({ ...modal, show: false })}
              />
              <ErrorModal
                displayCloseBtn={errorModal?.displayCloseBtn}
                title={errorModal?.title}
                content={errorModal?.content}
                show={errorModal?.show}
                onClose={() => setErrorModal({ ...errorModal, show: false })}
              />
              <MessageWarning
                data={modalWarning.data}
                onClose={() => setModalWarning({ ...modalWarning, show: false })}
                show={modalWarning.show}
                onClickCheckBox={handleChangeWarning}
              />
            </div>
          )}
          {tab === 4 && <CastReport />}
          <SideBar
            messageDetailData={messageDetailData}
            active={2}
            link={'offer'}
            listPost={listPost}
          />
        </div>
        <div className="footer-gray message-footer">© BIJIN&Co.</div>
      </div>
    </CastLayout>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = context.req.cookies['SESSION'] ?? ''
  const host = context.req.headers['host'] ?? ''
  const subdomain = context.req.headers['host'] ?? ''
  const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`

  const auth = await modelResourceApi.fetchAuth({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })
  const configApi = { 'X-XSRF-TOKEN': xsrfToken, Cookie: authCookie, host: subdomain, 'X-HOST': subdomain }

  if (!auth) {
    return {
      redirect: {
        permanent: false,
        destination: '/cast/login-form',
      },
    }
  }
  return {
    props: {
      xsrfToken,
      sessionToken,
      host,
      configApi,
    },
  }
}
export default OfferMessage
