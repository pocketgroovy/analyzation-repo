import { GetServerSideProps, NextPage } from 'next';
import Header from '../../../../../components/public/agent/header';
import Main from '../../../../../components/public/agent/main';
import Footer from '../../../../../components/public/agent/footer';
import Tile from '../../../../../components/public/agent/tile';
import clientResource from '../../../../../services/clientResource';
import TagManager from 'react-gtm-module';
import { useEffect } from 'react';
import { useRouter } from 'next/router';
const Page: NextPage = ({ agent, castList, agentCode }: any) => {
    const router = useRouter()
    useEffect(() => {
      if (agent == null || agent == '') {
        router.push('https://cloudcasting.jp/404');
      }
        TagManager.initialize({ gtmId: 'GTM-K6DXPC6' });
      }, [agent]);
      if (agent == null || agent == '') {
        return null;
      }
    return (

        <div>
            <head>
              <title>{agent.title}</title>
              <meta name="og:title" content={agent.title} />
              <meta property="og:url" content={`https://cloudcasting.jp/client/public/register/agency/?code=${agent.code}`} />
              <meta name="Description" content={agent.description} />
              <meta name="Keywords" content="モデル,タレント,芸能人,キャスティング,出演依頼,仕事依頼,講師,講演会" />
              <meta property="og:type" content="website"/>
              <meta property="og:locale" content="ja_JP" />
              <meta property="og:image" content="https://cloudcasting.jp/images/ogp_cc.png" />
              <meta property="og:site_name" content="CLOUDCASTING" />
              <meta property="fb:app_id" content="1730180843936498" />
              <meta property="og:description" content={agent.description} />
              <link rel="canonical" href="https://cloudcasting.jp/client/public/register/agency/" />
            </head>
            <Header agentCode={agentCode} ></Header>
            <Main agent={agent} castList={castList}></Main>
            <Footer></Footer>
            <Tile agentCode={agentCode}></Tile>
        </div>
    );
};


export const getServerSideProps: GetServerSideProps = async ({ params, query, req }) => {
    const subdomain = req.headers['host'] ?? '';
    const { code } = query;
  
    let obj = await clientResource.getAgent(code, subdomain);
    let agent = obj?.data ?? null;
    let castList = agent?.cast ?? null;

    return {
      props: {
        agent: agent,
        castList: castList,
        agentCode: code,
      }, 
    };
  };

export default Page