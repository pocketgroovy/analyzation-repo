/**
 * Created by k-kato on 2016/09/05.
 */
(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('agencyType',
        {
            0 : "種別なし",
            1 : "salon",
            2 : "yahoo",
            3 : "vasily",
            4 : "crluo",
            5 : "hope"
        });
})();