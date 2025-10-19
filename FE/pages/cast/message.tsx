import Cookies from 'js-cookie'
import _ from 'lodash'
import { GetServerSideProps, NextPage } from 'next'
import React, { useEffect, useState } from 'react'
import MessageItem from '../../components/cast-message/message-item/message-item'

import MessageTop from '../../components/cast-message/message-top/message-top'
import NoData from '../../components/cast-message/no-data/no-data'
import Paginate from '../../components/common/Paginate/Paginate'
import Tab from '../../components/common/Tab/Tab'
import CastLayout from '../../components/layouts/cast-layout/cast-layout'
import useMessage from '../../hooks/useMessage'
import { formatAuthToken } from '../../utils/formats'
import modelResourceApi from '../../services/modelResource'

const Message = ({ xsrfToken, sessionToken, host, dataCountAdmin }: any) => {
  const [listMessage, setListMessge] = useState<any>({})
  const [auth, setAuth] = useState<any>({})
  const [paramSearch, setParamSearch] = useState<any>({ currentPage: 0, totalPage: 100, tabSearch: 1 })
  const [session, setSession] = useState<any>(null)
  const { getListMessage, getMessageData, messageData } = useMessage()

  useEffect(() => {
    setSession({ session: sessionToken, xsrfToken, host })
  }, [])

  useEffect(() => {
    if (session) {
      handleSearch({
        currentPage: 0,
        totalPage: 100,
        tabSearch: 1,
        cookie: formatAuthToken(session?.session, session?.xsrfToken),
        xsrfToken: session?.xsrfToken,
        host,
      })
      getMessageData(
        { cookie: formatAuthToken(session?.session, session?.xsrfToken), xsrfToken: session?.xsrfToken, host },
        () => {},
        () => {}
      )
    }
  }, [session])

  useEffect(() => {
    setAuth(messageData?.data)
  }, [messageData?.data])

  useEffect(() => {
    const listMessageData = messageData?.list
    setListMessge(listMessageData)
  }, [messageData?.list])

  const handleClickTab = (param: any) => {
    if (param !== paramSearch?.tabSearch) {
      handleSearch({ tabSearch: param, currentPage: 0 })
    }
  }

  const handleChangePage = (page: number) => {
    handleSearch({ currentPage: page - 1 })
  }

  const handleSearch = (params: any) => {
    let search: any = { ...paramSearch }

    if (!_.isEmpty(params)) {
      search = { ...search, ...params }
    }

    getListMessage(
      { ...search },
      () => {
        setParamSearch(search)
      },
      () => {}
    )
  }

  return (
    <CastLayout auth={auth?.auth?.obj} isTopReduce={auth?.agencyCode !== 'GHHm'} displayFooter={false} isDisplayPaymentRecord={dataCountAdmin?.result}>  
      <>
        {auth?.client && <MessageTop client={auth} />}
        <Tab
          items={[{ label: 'すべて' }, { label: '未読' }, { label: '合格・検討中' }]}
          active={paramSearch?.tabSearch}
          onClickTab={handleClickTab}
        />
        <div
          className={['area-all'].join(' ')}
          style={{ paddingTop: '1rem', paddingBottom: '1rem', paddingLeft: 0, paddingRight: 0 }}
        >
          {listMessage?.content?.length > 0 ? (
            listMessage?.content?.map((message: any, index: number) => <MessageItem key={index} message={message} />)
          ) : (
            <NoData />
          )}
          <Paginate
            currentPage={listMessage?.number + 1}
            totalPage={listMessage?.totalPages}
            onChangePage={handleChangePage}
          />
          <div className="footer-gray">© BIJIN&Co.</div>
        </div>
      </>
    </CastLayout>
  )
}

export default Message

export const getServerSideProps: GetServerSideProps = async (context) => {
  const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = context.req.cookies['SESSION'] ?? ''
  const host = context.req.headers['host'] ?? ''
  const subdomain = context.req.headers['host'] ?? ''
  const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`
  const dataCountAdmin = await modelResourceApi.fetchCountAdminPaymentRecord({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  });
  return {
    props: {
      xsrfToken,
      sessionToken,
      host,
      dataCountAdmin: typeof dataCountAdmin?.data === 'object' ? dataCountAdmin?.data : null,
    },
  }
}
