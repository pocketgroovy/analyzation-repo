(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('informationPlaceValue',
                {
                   1 : "Webサイト",
                   2 : "Web広告（バナー広告など）",
                   3 : "Web動画",
                   4 : "雑誌紙面",
                   5 : "POP・ポスター",
                   6 : "地上波番組・CS番組",
                   7 : "街頭広告（サイネージなど）",
                   8 : "その他"
                });
})();
