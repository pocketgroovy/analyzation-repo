(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('countryValue',
                    {
                        "JP" : "日本",
                        "US" : "アメリカ",
                        "CN" : "中国",
                        "TW" : "台湾",
                        "KR" : "韓国",
                        "XX" : "その他 海外"
                    });
})();
