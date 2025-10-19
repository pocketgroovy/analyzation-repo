import { Box, Typography } from '@mui/material'

export type TTitlePageMoleculeProps = {
  title: string
}
const TitlePageMolecule = ({ title }: TTitlePageMoleculeProps) => {
  return (
    <Box sx={{ boxShadow: '0 0 4px 0 rgba(0, 0, 0, 0.02)' }}>
      <Box sx={{ backgroundColor: '#ffffff', paddingX: 3, paddingY: 3 }}>
        <Typography variant="h3" fontSize={16} color={'#323140'} fontFamily={'HiraginoSans-W4'}>
          {title}
        </Typography>
      </Box>
    </Box>
  )
}

export default TitlePageMolecule
