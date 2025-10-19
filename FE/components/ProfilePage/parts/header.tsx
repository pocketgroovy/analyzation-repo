const Header = ({ model, title, isTop, description, keywords, isNoIndex }: any) => {
    return (
        <head>
            <base href="/" />
            <meta charSet="UTF-8" />
            <meta name="viewport" content="width=device-width,initial-scale=1.0" />
            {model && model.isOpenProfile == 0 ? <meta name="robots" content="noindex" /> : <></>}
            <title>{title}</title>
            <link rel="shortcut icon" type="image/x-icon" href="/images/favicon.ico" />
            <link rel="apple-touch-icon-precomposed" href="/images/apple-touch-icon-precomposed.png" />
            {model && isTop ? <div>
                <link rel="canonical" href={`https://cloudcasting.jp/profile/${model.profileCode}`} />
            </div> : null}

            <meta property="fb:app_id" content="837141063062497" />
            <meta property="og:type" content="website" />
            <meta property="og:title" content={title} />
            <meta property="og:url" content="https://cloudcasting.jp/client/home/search" />
            <meta property="og:site_name" content="CLOUDCASTING" />
            <meta property="og:locale" content="ja_JP" />
            <meta property="og:image" content="https://cloudcasting.jp/images/ogp_cc.png" />
            <meta property="og:description" content={description} />
            <meta name="description" content={description} />
            <meta name="keywords" content={keywords} />
            {isNoIndex ? <meta name="googlebot" content="noindex" /> : null}
            <link href="https://use.fontawesome.com/releases/v5.6.1/css/all.css" rel="stylesheet" />

            <style>
                {`.modal-content {
                    position: relative;
                top: 100px;
        }`}
            </style>

            <style>
       {` /* Google Chrome, Safari, Opera 15+, Android, iOS */
        ::-webkit-input-placeholder {
            color: #ccc; }

        /* Firefox 18- */
        :-moz-placeholder {
            color: #ccc; opacity: 1; }

        /* Firefox 19+ */
        ::-moz-placeholder {
            color: #ccc; opacity: 1; }

        /* IE 10+ */
        :-ms-input-placeholder {
            color: #ccc; }`}
    </style>
    <script type="text/javascript" src="https://cdnjs.cloudflare.com/ajax/libs/lightbox2/2.10.0/js/lightbox.min.js"></script>
        </head>
        
    )
}
export default Header;