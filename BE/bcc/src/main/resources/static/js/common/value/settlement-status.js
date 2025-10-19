(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('settlementStatus',
                {
                   0: "--",
                   1: "成立 決済待ち",
                   2: "成立 決済完了",
                });
})();
