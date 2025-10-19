(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('castCategoryGenreValue',
                {
                    1: {
                        label: 'モデル',
                        code: 'model',
                        caption: '商品やサービスをより魅力的に魅せるモデルを探す',
                        hasGenre: [
                            { id: 157, label: '女性モデル', image: 'castgenreImage.png', code: 'femalemodel' },
                            { id: 18, label: '男性モデル', image: 'castgenreImage.jpg', code: 'mensmodel' },
                            { id: 12, label: '外国人・ハーフモデル', image: 'castgenreImage.jpg', code: 'worlds' },
                            { id: 158, label: 'ティーン・キッズモデル', image: 'castgenreImage.png', code: 'teenkidsmodel' },
                            { id: 11, label: 'ママモデル', image: 'castgenreImage.jpg', code: 'mamasmodel' },
                            { id: 127, label: 'グラビアモデル', image: 'castgenreImage.jpg', code: 'gravuremodel' },
                            { id: 126, label: 'レースクイーン', image: 'castgenreImage.jpg', code: 'racequeen' },
                            { id: 125, label: 'パーツモデル', image: 'castgenreImage.jpg', code: 'partsmodels' }
                        ]
                    },
                    2: {
                        label: 'インフルエンサー',
                        code: 'influencer',
                        caption: 'コミュニティに発言力があるインフルエンサーを探す',
                        hasGenre: [
                            { id: 159, label: 'インスタグラマー', image: 'castgenreImage.png', code: 'instagrammer' },
                            { id: 160, label: 'アルファツイッタラー', image: 'castgenreImage.png', code: 'alphatwitterer' },
                            { id: 117, label: 'ユーチューバー', image: 'castgenreImage.png', code: 'youtuber' },
                            { id: 35, label: 'ブロガー', image: 'castgenreImage.png', code: 'blogger' },
                            { id: 144, label: 'ティックトッカー', image: 'castgenreImage.png', code: 'tiktoker' },
                            { id: 161, label: 'ライバー', image: 'castgenreImage.png', code: 'liver' },
                            { id: 162, label: 'デリスタグラマー', image: 'castgenreImage.png', code: 'delistagrammar' },
                            { id: 60, label: 'ママスタグラマー', image: 'castgenreImage.jpg', code: 'mamainstagrammer' }
                        ]
                    },
                    3:  {
                        label: '俳優・女優',
                        code: 'actor',
                        caption: '動画に映える表現力豊かな演技ができる俳優・女優を探す',
                        hasGenre: [
                            { id: 163, label: '映画・ドラマ', image: 'castgenreImage.png', code: 'movies' },
                            { id: 164, label: '舞台', image: 'castgenreImage.png', code: 'stage' },
                            { id: 165, label: 'エキストラ', image: 'castgenreImage.png', code: 'extra' },
                            { id: 166, label: '子役', image: 'castgenreImage.png', code: 'child' }
                        ]
                    },
                    4: {
                        label: 'スペシャリスト・講師',
                        code: 'specialist',
                        caption: '業界に精通し特化したスキルをもつスペシャリストを探す',
                        hasGenre: [
                            { id: 167, label: 'アナウンサー', image: 'castgenreImage.png', code: 'announcer' },
                            { id: 6, label: 'MC・司会', image: 'castgenreImage.jpg', code: 'masterofceremonies' },
                            { id: 9, label: 'ライター・エディター', image: 'castgenreImage.jpg', code: 'writers' },
                            { id: 5, label: '声優・ナレーター', image: 'castgenreImage.jpg', code: 'narrator' },
                            { id: 168, label: 'フィットネス・ダイエット', image: 'castgenreImage.png', code: 'fitness' },
                            { id: 169, label: '政治・経済アナリスト', image: 'castgenreImage.png', code: 'politicaleconomy' },
                            { id: 170, label: 'スポーツコメンテーター', image: 'castgenreImage.png', code: 'sportscommentator' }
                        ]
                    },
                    5: {
                        label: '芸人',
                        code: 'comedian',
                        caption: 'イベントやコンテンツを楽しく盛り上げる芸人を探す',
                        hasGenre: [
                            { id: 124, label: 'お笑い', image: 'castgenreImage.jpg', code: 'comedy' },
                            { id: 171, label: 'ものまね', image: 'castgenreImage.png', code: 'imitation' },
                            { id: 44, label: '地域', image: 'castgenreImage.png', code: 'sumimasu_yoshimoto' },
                            { id: 172, label: '落語・漫談', image: 'castgenreImage.png', code: 'rakugo' }
                        ]
                    },
                    6: {
                        label: 'パフォーマー',
                        code: 'performer',
                        caption: '見る人を惹きつけるステージを創り出すパフォーマーを探す',
                        hasGenre: [
                            { id: 55, label: 'ダンサー', image: 'castgenreImage.jpg', code: 'dancer' },
                            { id: 173, label: 'バンド・シンガー', image: 'castgenreImage.png', code: 'singer' },
                            { id: 174, label: '演奏家', image: 'castgenreImage.png', code: 'performer' },
                            { id: 36, label: 'クラブDJ', image: 'castgenreImage.jpg', code: 'dj_music' },
                            { id: 175, label: 'ヒューマンビートボックス', image: 'castgenreImage.png', code: 'humanbeatbox' }
                        ]
                    },
                    7: {
                        label: 'クリエイター',
                        code: 'creator',
                        caption: '撮影などのコンテンツ制作をサポートするクリエイターを探す',
                        hasGenre: [
                            { id: 137, label: 'カメラマン', image: 'castgenreImage.png', code: 'photographer' },
                            { id: 176, label: 'ヘアメイク・メイクアップ', image: 'castgenreImage.png', code: 'hairmakeup' },
                            { id: 177, label: '作曲・編曲', image: 'castgenreImage.png', code: 'composition' },
                            { id: 178, label: '伝統芸能', image: 'castgenreImage.png', code: 'traditionalculture' }
                        ]
                    },
                    8: {
                        label: 'アスリート',
                        code: 'athlete',
                        caption: 'さまざまなスポーツ種目で活躍する・活躍したアスリートを探す',
                        hasGenre: [
                            { id: 139, label: 'プロ野球', image: 'castgenreImage.png', code: 'baseball' },
                            { id: 179, label: 'サッカー', image: 'castgenreImage.png', code: 'football' },
                            { id: 180, label: 'エクストリームスポーツ', image: 'castgenreImage.png', code: 'extremesports' },
                            { id: 138, label: '国際大会出場アスリート', image: 'castgenreImage.png', code: 'olympic_participation' }
                        ]
                    }

                });
})();