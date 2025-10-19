import { Box, IconButton, Stack, Typography } from '@mui/material'
import ArrowForwardIosIcon from '@mui/icons-material/ArrowForwardIos'
import { useRouter } from 'next/router'
import style from './style.module.css'

const Footer = ({ items }: any) => {
  const router = useRouter()
  return (
    <>
      <div className={style['footer-container-box']}>
        {items?.map((item: any, index: number) => (
          <Box
            className={`${style['footer-content-box']} ${index % 2 === 1 ? style['odd-item'] : style['even-item']}`}
            key={index}
            onClick={() => {
              router.push(item?.link)
            }}
          >
            <div className={style['footer-content-text']}>
              <Typography variant="h2" fontSize={16} color={'#323140'} fontWeight={'normal'}>
                {item.name}
              </Typography>
            </div>
          </Box>
        ))}
      </div>
      <div className={style['copy-right']}>© BIJIN&Co.</div>
    </>
  )
}

export default Footer
