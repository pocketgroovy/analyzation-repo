(function(){
    'use strict';

    var app = angular.module('BijinApp');
    app.value('noticeCategoryType', {
        0: '事務局からのお知らせ',
        1: 'システムに関するお知らせ',
        2: '指名オファー',
        3: '募集オファー'
    });
})();