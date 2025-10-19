(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('isOpenProfile',
        {
            "公開" :  1,
            "非公開" :  0
        });
})();