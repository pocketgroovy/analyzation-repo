(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('usageCorporateAbbreviationValue',  
                [
                   {key : 1,value : "先頭に使う"},
                   {key : 2,value : "末尾に使う"},
                   {key : 0,value : "なし"}
                ]);
})();