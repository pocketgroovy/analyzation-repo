(function(){
    'use strict';

    var app = angular.module('BijinApp');
    
    // 案件の有効期限 稼働終了日から28日（day）
    app.value('jobActiveLimit', 28); 
})();