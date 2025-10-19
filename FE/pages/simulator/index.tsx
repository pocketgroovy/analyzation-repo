import { GetServerSideProps, NextPage } from 'next'
import { useState } from 'react'
import adminResource from 'services/adminResource'
import clientResource from 'services/clientResource'
import Layout from '~/client/common/Layout'
import Modal from '~/simulator/common/Modal/Modal'
import SimulatorTop from '~/simulator/top/Top'
import style from '~/simulator/top/style.module.css'

const Top: NextPage = ({castCount, isLogin, client }: any) => {
  const [showModal, setShowModal] = useState(() => {
    if (typeof window !== 'undefined') {
      return localStorage.getItem('displayModal') ? localStorage.getItem('displayModal') : 1
    }
  })

  const handleCloseModal = () => {
    setShowModal(0)
    localStorage.setItem('displayModal', '0')
  }
  return (
    <>
      <Layout islogin={isLogin} castCount={castCount} client={client}>
        <div
          className={style['container']}
          style={{ marginTop: isLogin ? '62px' : '130px', borderBottom: '1px solid #ddd' }}
        >
          <SimulatorTop />
        </div>
      </Layout>
      {showModal == 1 && <Modal onClose={handleCloseModal} />}
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async ({ req }) => {
  const xsrfToken = req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = req.cookies['SESSION'] ?? ''
  const subdomain = req.headers['host'] ?? ''

  const authCookie = `XSRF-TOKEN=${xsrfToken}; SESSION=${sessionToken}`
  let isLoginObj = await clientResource.isLogin(authCookie, subdomain)
  let clientInfo = await clientResource.getClientInfo(authCookie, subdomain)
  let castCountObj = await adminResource.getCastCount(xsrfToken)
  let castCount = castCountObj.data ?? 0
  let isLogin = isLoginObj?.data ?? false
  let client = clientInfo?.data ?? null
  return {
    props: {
      isLogin: isLogin,
      client: client,
      castCount: castCount
    },
  }
}

export default Top
