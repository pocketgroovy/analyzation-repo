import { GetServerSideProps } from 'next'
import { useRouter } from 'next/router'
import { useEffect, useState } from 'react'
import { ImagesListType } from 'react-spring-lightbox'
import modelResourceApi from 'services/modelResource'
import myPageApi from 'services/mypageResource'
import CastProfLayout from '~/layouts/cast-layout/cast-prof-layout'
import style from '~/layouts/cast-layout/castprofstyle.module.css'
import TabLimited from '~/ProfilePage/CastProfBody/TabLimited'
import TabPhoto from '~/ProfilePage/CastProfBody/TabPhoto'
import TabSkill from '~/ProfilePage/CastProfBody/TabSkill'
import TabTop from '~/ProfilePage/CastProfBody/TabTop'
import TabHead from '~/ProfilePage/CastProfHead/TabHead'
import TabHeadMenu from '~/ProfilePage/CastProfHead/TabHeadMenu'

const MypageProfile = ({ data, dataCountAdmin, hasBankAccount }: any) => {
  const router = useRouter()
  const [tabHead, setTabHead] = useState(1)
  const images: ImagesListType = [
    data?.modelOne?.bmsImageHash1,
    data?.modelOne?.image2,
    data?.modelOne?.image3,
    data?.modelOne?.image4,
  ]
  .filter((image) => image)
  .map((image) => ({ src: `${image}`, alt: '' }))
  
  useEffect(() => {
    if (!data) {
      router.push('/cast/login-form')
    }
  }, [router])
  if (!data) {
    return null
  }
  return (
    <>
      <CastProfLayout
        data={data}
        isDisplayPaymentRecord={dataCountAdmin?.result}
        title="CLOUDCASTING"
        displayFooter={true}
        hasBankAccount={hasBankAccount}
      >
        <div className={style['pc']}>
          <TabHead />
        </div>
        <TabHeadMenu
          tabHead={tabHead}
          onChange={(value: number) => {
            setTabHead(value)
          }}
        />
        {tabHead === 1 && (
          <TabTop
            images={images}
            data={data}
            onChange={(value: number) => {
              setTabHead(value)
            }}
          />
        )}
        {tabHead === 2 && <TabSkill data={data} />}
        {tabHead === 3 && <TabPhoto images={images} />}
        {tabHead === 4 && <TabLimited data={data} />}
      </CastProfLayout>
    </>
  )
}

export const getServerSideProps: GetServerSideProps = async (context) => {
  const xsrfToken = context.req.cookies['XSRF-TOKEN'] ?? ''
  const sessionToken = context.req.cookies['SESSION'] ?? ''
  const subdomain = context.req.headers['host'] ?? ''

  const authCookie = `SESSION=${sessionToken};XSRF-TOKEN=${xsrfToken}`

  const res = await myPageApi.fetchProfileData({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  const result = await myPageApi.getbankResource({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  const dataCountAdmin = await modelResourceApi.fetchCountAdminPaymentRecord({
    'X-XSRF-TOKEN': xsrfToken,
    Cookie: authCookie,
    host: subdomain,
    'X-HOST': subdomain,
  })

  return {
    props: {
      data: typeof res?.data === 'object' ? res?.data : null,
      dataCountAdmin: typeof dataCountAdmin?.data === 'object' ? dataCountAdmin?.data : null,
      hasBankAccount: result?.data?.result,
    },
  }
}

export default MypageProfile
