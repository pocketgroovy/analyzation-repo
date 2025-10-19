import style from './style.module.css'
import { IconButton } from '@mui/material'
import ArrowBackIosIcon from '@mui/icons-material/ArrowBackIos'
import { useRouter } from 'next/router'

const PageHeader = () => {
  const router = useRouter()
  return (
    <div className={style['config-header']}>
      <div className={style['header-container']}>
        <div
          className={style['config-header__icon']}
          onClick={() => {
            router.push('/cast/setting')
          }}
        />
        <div className={style['config-header__text']}>メールマガジン設定</div>
      </div>
    </div>
  )
}

export default PageHeader
