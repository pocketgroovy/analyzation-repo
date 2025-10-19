import { Box, Grid, Typography } from '@mui/material'
import Link from 'next/link'

const ItemInfomation = ({
  title,
  value,
  link,
  target,
  isEnterprise,
}: {
  title: string
  value?: string
  link?: string
  target?: string
  isEnterprise?: boolean
}) => {
  return (
    <Box paddingX={1} width={'100%'}>
      <Grid container columnSpacing={1} alignItems={'center'} height={60}>
        <Grid item xs={4} display={'flex'} alignItems={'center'}>
          <Typography color={'#48485a'} fontSize={12} fontWeight={300}>
            {title}
          </Typography>
        </Grid>
        <Grid item xs={8} display={'flex'} alignItems={'center'}>
          {value && (
            <Typography color={'#48485a'} fontSize={12} fontWeight={300}>
              {value}
            </Typography>
          )}
          {link && (
            <Link href={link} passHref>
              <a target={target || '_self'} rel="noopener noreferrer">
                <Typography
                  color={isEnterprise ? '#1faede' : '#fdb650'}
                  style={{ cursor: 'pointer' }}
                  fontSize={12}
                  fontWeight={300}
                >
                  {link}
                </Typography>
              </a>
            </Link>
          )}
        </Grid>
      </Grid>
    </Box>
  )
}

export default ItemInfomation
