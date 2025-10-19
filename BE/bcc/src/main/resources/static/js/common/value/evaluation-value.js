(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('evaluationValue',
                {
                    0 : "--",
                    1 : "★1 以上",
                    2 : "★2 以上",
                    3 : "★3 以上",
                    4 : "★4 以上"
                });
})();
