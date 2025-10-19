(function(){
    'use strict';

    let app = angular.module('BijinApp');
    app.value('searchCastByPurposeAreaValue',
        {
            1: [1,2,3,4,5,6,7],
            2: [8,9,10,11,12,13,14],
            3: [15,16,17,18,19,20,21,22,23,24],
            4: [25,26,27,28,29,30],
            5: [31,32,33,34,35,36,37,38,39],
            6: [40,41,42,43,44,45,46]
        }
    );
})();