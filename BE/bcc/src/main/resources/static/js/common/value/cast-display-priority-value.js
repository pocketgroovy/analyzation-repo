(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('castDisplayPriorityValue',
            [
                {key:4, value:"S"},
                {key:3, value:"A"},
                {key:2 ,value:"B"},
                {key:1 ,value:"C"}
            ]);
})();
