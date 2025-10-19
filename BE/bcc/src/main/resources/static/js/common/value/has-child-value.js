(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('hasChildValue',
        {
            "なし" :  false,
            "あり" :  true
        });

    app.value('hasChildValueForEnterprise',
        {
            "なし" : false,
            "あり" : true,
            "---" : null
        });
    
})();