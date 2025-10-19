(function(){
    'use strict';

    var app = angular.module('BijinApp');
    
    // 候補者リストの公開期間（day）
    app.value('jobOpenLimit', 28); 
})();