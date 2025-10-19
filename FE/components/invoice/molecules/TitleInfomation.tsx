import { Box, Typography } from '@mui/material'

const TitleInfomation = ({ title }: { title: string }) => {
  return (
    <Box height={60} display={'flex'} alignItems={'center'} paddingX={1}>
      <Typography color={'#48485a'} fontSize={18} fontWeight={600}>
        {title}
      </Typography>
    </Box>
  )
}

export default TitleInfomation
