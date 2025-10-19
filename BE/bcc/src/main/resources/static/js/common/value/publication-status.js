(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('publicationStatus',  
                {
                   0 : "未公開",
                   1 : "公開済",
                   2 : "ブロック"
                });
})();