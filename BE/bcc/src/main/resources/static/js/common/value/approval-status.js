(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('approvalStatus',  
                {
                   0 : "下書き",
                   1 : "申請中",
                   2 : "承認済",
                   3 : "否認",
                   4 : "取下げ"
                });
})();