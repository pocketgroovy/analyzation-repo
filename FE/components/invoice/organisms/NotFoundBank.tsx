import { Stack, Typography } from '@mui/material'
import SearchIcon from '@mui/icons-material/Search'

const NotFoundBank = ({ title, description }: any) => {
  return (
    <Stack paddingY={3} flexDirection={'column'} justifyContent={'center'} alignItems={'center'} gap={2}>
      <SearchIcon fontSize="large" sx={{ color: '#a4a5ab' }} />
      <Typography fontWeight={700} fontSize={14} variant="body1" fontFamily={'HiraginoSans-W6'}>
        {title || '該当する金融機関はありません'}
      </Typography>
      <Typography fontSize={12} marginY={0.5} variant="body2" fontFamily={'HiraginoSans-W3'}>
        {description || '別のキーワードで再度検索してください。'}
      </Typography>
    </Stack>
  )
}

export default NotFoundBank
