(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('hasMarriageValue',
        {
            "未婚" :  false,
            "既婚" :  true
        });

        app.value('hasMarriageValueForEnterprise',
        {
            "未婚" : false,
            "既婚" : true,
            "---" : null
        });
})();