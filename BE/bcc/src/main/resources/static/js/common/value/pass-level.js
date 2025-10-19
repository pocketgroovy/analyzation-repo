(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('passLevel',  
                {
                   0 : "ENTRY - エントリー",
                   1 : "BEGINNER - ビギナー",
                   2 : "REGULAR - レギュラー",
                   3 : "PREMIUM - プレミアム"
                });
})();